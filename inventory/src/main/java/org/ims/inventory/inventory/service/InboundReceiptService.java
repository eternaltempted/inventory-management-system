package org.ims.inventory.inventory.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.InvalidDateException;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.model.VatRate;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.VatCalculator;
import org.ims.inventory.inventory.dto.InboundReceiptDTO.*;
import org.ims.inventory.inventory.model.Inventory;
import org.ims.inventory.inventory.model.Product;
import org.ims.inventory.inventory.model.ProductBatch;
import org.ims.inventory.inventory.model.document.DocumentStatus;
import org.ims.inventory.inventory.model.document.InboundReceipt;
import org.ims.inventory.inventory.model.document.InboundReceiptItem;
import org.ims.inventory.inventory.model.document.InboundReceiptItem.InboundReceiptItemId;
import org.ims.inventory.inventory.repository.*;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.user.model.Counterparty;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.CounterpartyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service @Validated @RequiredArgsConstructor
public class InboundReceiptService {

    private final InboundReceiptRepository receipts;
    private final CounterpartyRepository counterparties;
    private final ProductRepository products;
    private final ProductBatchRepository batches;
    private final AccountRepository accounts;
    private final VatRateRepository rates;
    private final InboundReceiptItemRepository receiptItems;
    private final InventoryRepository inventory;

    @Transactional
    public InboundReceiptResponse createReceipt(
            InboundReceiptRequest dto,
            AccountPrincipal principal
    ) {
        Account user = accounts.getReferenceById(principal.getAccountId());
        Counterparty counterparty = counterparties.findById(dto.counterpartyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Контрагента не знайдено."
                ));
        String title = FieldNormalizer.toSentenceCase(dto.title());

        if (receipts.existsByTitle(title)) {
            throw new ResourceAlreadyExistsException(
                    "Накладна з такою назвою вже існує."
            );
        }

        InboundReceipt receipt = new InboundReceipt(
                title,
                DocumentStatus.DRAFT,
                counterparty,
                user
        );

        return InboundReceiptResponse.toResponse(receipts.save(receipt));
    }

    @Transactional
    public InboundReceiptResponse updateHeader(
            Long id,
            InboundReceiptUpdateRequest dto,
            AccountPrincipal principal
    ) {
        InboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));

        Counterparty counterparty = counterparties.findById(dto.counterpartyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Контрагента не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Редагувати можна лише чернетку накладної."
            );
        }

        OffsetDateTime date = dto.deliveredAt();

        if (date == null || date.isAfter(OffsetDateTime.now())) {
            throw new InvalidDateException(
                    "Дата надходження прибуткової накладної не має бути пізніше за сьогодні."
            );
        }

        Account user = accounts.getReferenceById(principal.getAccountId());
        receipt.changeHeader(
                FieldNormalizer.toSentenceCase(dto.title()),
                counterparty,
                dto.deliveredAt(),
                user
        );
        return InboundReceiptResponse.toResponse(receipt);
    }

    @Transactional(readOnly = true)
    public InboundReceiptResponse getReceipt(Long id) {
        return receipts.findById(id)
                .map(InboundReceiptResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));
    }

    @Transactional
    public void deleteDraft(Long id) {
        InboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));
        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Видаляти можна лише чернетку накладної."
            );
        }

        receipts.delete(receipt);
    }

    @Transactional
    public InboundReceiptItemResponse addItem(
            Long receiptId,
            InboundReceiptItemRequest dto,
            AccountPrincipal principal
    ) {
        Account issuer = accounts.getReferenceById(principal.getAccountId());

        InboundReceipt receipt = receipts.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Додавати товари можна лише до чернетки."
            );
        }

        Product product = products.findById(dto.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару #%d не знайдено.", dto.productId())
                ));

        ProductBatch batch = batches.save(
                new ProductBatch(product,
                        dto.batchNumber(),
                        dto.expiryDate(),
                        issuer
                )
        );

        VatRate vatPercentage = rates.findById(dto.vatPercentage())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Відсоток ПДВ (%s) не знайдено.", dto.vatPercentage())
                ));
        BigDecimal rate = vatPercentage.getRate();

        if (dto.qtyAccepted().compareTo(dto.qtyDelivered()) > 0) {
            throw new BusinessRuleViolationException(
                    "Прийнята кількість не може перевищувати доставлену."
            );
        }

        BigDecimal deviation = dto.qtyDelivered().subtract(dto.qtyAccepted());
        String reason = dto.reasonOfDeviation();

        if (deviation.signum() != 0 && (reason == null
                || reason.isBlank())) {
            throw new BusinessRuleViolationException(
                    "Причина відхилення кількості фактично отриманого товару відсутня."
            );
        }

        BigDecimal price = dto.unitPrice();
        BigDecimal priceWithoutVat = price.multiply(dto.qtyAccepted());
        BigDecimal priceWithVat = VatCalculator.calculate(priceWithoutVat, rate);

        InboundReceiptItem item = new InboundReceiptItem(
                receipt,
                batch,
                priceWithoutVat,
                priceWithVat,
                vatPercentage,
                dto.qtyAccepted(),
                dto.qtyDelivered(),
                deviation,
                reason,
                dto.unitPrice()
        );

        receipt.updateTotalSum(priceWithVat, priceWithoutVat, issuer);
        return InboundReceiptItemResponse.toResponse(receiptItems.save(item), rate);
    }

    @Transactional(readOnly = true)
    public InboundReceiptItemResponse getItem(InboundReceiptItemId id) {
        return receiptItems.findById(id)
                .map(item -> InboundReceiptItemResponse.toResponse(item, item.getVatPercentage().getRate()))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Позицію прибуткової накладної не знайдено."
                ));
    }

    @Transactional(readOnly = true)
    public List<InboundReceiptItemResponse> getItems(
            Long receiptId
    ) {
        return receiptItems.findAllByInboundReceipt_Id(receiptId)
                .stream()
                .map(item -> InboundReceiptItemResponse
                        .toResponse(item, item.getVatPercentage().getRate()))
                .toList();
    }

    @Transactional
    public void removeItem(
            Long receiptId, Long batchId,
            AccountPrincipal principal
    ) {

        InboundReceiptItemId id = new InboundReceiptItemId(receiptId, batchId);

        InboundReceipt receipt = receipts.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткової накладної не знайдено."
                ));

        InboundReceiptItem item = receiptItems.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Позиції прибуткової накладної (#%s) не знайдено.", id)
                ));

        Account user = accounts.getReferenceById(principal.getAccountId());

        if (item.getInboundReceipt().getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Видалення позиції можливе лише під час формування прибуткової накладної"
            );
        }

        ProductBatch batch = item.getBatch();
        receipt.removeFromTotalSum(item.getPriceWithoutVat(), item.getPriceWithVat());

        receiptItems.delete(item);
        batches.delete(batch);

        receipt.setUserOnUpdate(user);
    }

    @Transactional
    public InboundReceiptResponse post(
            Long id,
            AccountPrincipal principal

    ) {
        InboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Проводити можна лише чернетку накладної."
            );
        }

        if (receipt.getDeliveredAt() != null && receipt.getDeliveredAt().isAfter(OffsetDateTime.now())) {
            throw new InvalidDateException(
                    "Дата надходження прибуткової накладної не має бути пізніше за сьогодні."
            );
        }

        List<InboundReceiptItem> items = receiptItems.findAllByInboundReceipt_Id(id);

        if (items.isEmpty()) {
            throw new BusinessRuleViolationException(
                    "Прибуткова накладна не може бути проведена без товарів."
            );
        }

        BigDecimal totalPriceWithoutVat = BigDecimal.ZERO;
        BigDecimal totalPriceWithVat = BigDecimal.ZERO;

        for (InboundReceiptItem item : items) {
            ProductBatch batch = item.getBatch();

            if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(LocalDate.now())) {
                throw new InvalidDateException(
                        String.format("Термін придатності товару #%s не має бути раніше за сьогоднішню.", item.getId())
                );
            }

            Product product = batch.getProduct();
            if (product.requiresExpiryControl() && batch.getExpiryDate() == null) {
                throw new BusinessRuleViolationException(
                        String.format("Товар #%s вимагає контролю терміну придатності.", product.getSku())
                );
            }

            BigDecimal qtyAccepted = item.getQtyAccepted();
            BigDecimal qtyDelivered = item.getQtyDelivered();

            if (qtyAccepted.signum() < 0 || qtyDelivered.signum() < 0) {
                throw new BusinessRuleViolationException(
                        String.format("Кількість прийнятого товару (#%s) не має бути нижчою за нуль.", item.getId())
                );
            }

            BigDecimal qtyDeviation = item.getQtyDeviation();
            if (qtyDeviation.signum() != 0 && (item.getReasonOfDeviation() == null
                    || item.getReasonOfDeviation().isBlank())) {
                throw new BusinessRuleViolationException(
                        String.format("Причина відхилення не має бути пустою, коли відхилення присутнє (%s)", qtyDeviation)
                );
            }

            BigDecimal rate = item.getVatPercentage().getRate();

            if (rate == null) {
                throw new BusinessRuleViolationException(
                        "Відсоток ПДВ не має бути null."
                );
            }

            if (rate.signum() < 0 || rate.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BusinessRuleViolationException(
                        "Відсоток ПДВ повинен бути в діапазоні від 0% до 100%."
                );
            }

            totalPriceWithoutVat = totalPriceWithoutVat.add(item.getPriceWithoutVat());
            totalPriceWithVat = totalPriceWithVat.add(VatCalculator.calculate(item.getPriceWithoutVat(), rate));

            Inventory inv = inventory.findByBatch_Id(batch.getId())
                    .orElseGet(() -> Inventory.forBatch(batch));
            inv.increaseQty(qtyAccepted);
            inventory.save(inv);
        }

        Account issuer = accounts.getReferenceById(principal.getAccountId());

        receipt.setDeliveryDate(
                receipt.getDeliveredAt() == null
                        ? OffsetDateTime.now()
                        : receipt.getDeliveredAt(), issuer);
        receipt.updateTotalSum(totalPriceWithoutVat, totalPriceWithVat, issuer);
        receipt.markAsCompleted(issuer);

        return InboundReceiptResponse.toResponse(receipt);
    }
}