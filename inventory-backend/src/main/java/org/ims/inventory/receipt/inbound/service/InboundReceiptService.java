package org.ims.inventory.receipt.inbound.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.InvalidDateException;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.VatCalculator;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO.*;
import org.ims.inventory.stock.domain.Inventory;
import org.ims.inventory.catalog.domain.Product;
import org.ims.inventory.stock.domain.ProductBatch;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptItemRepository;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptRepository;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.CounterpartyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Клас-сервіс для керування прибутковими накладними підприємства.
 * Використовується REST-контролером <code>InboundReceiptController</code> для доступу до бази даних
 * для отримання інформації з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@Validated
@RequiredArgsConstructor
public class InboundReceiptService {

    private final InboundReceiptRepository receipts;
    private final CounterpartyRepository counterparties;
    private final AccountRepository accounts;
    private final InboundReceiptItemRepository receiptItems;
    private final InventoryRepository inventory;
    private final ProductBatchRepository batches;

    /**
     * Створення чернетки прибуткової накладної.
     * @param dto екземпляр прибуткової накладної
     * @param principal користувач, що здійснює операцію створення чернетки
     * @return екземпляр створеної чернетки прибуткової накладної з даними, що збережені у базі даних
     */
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

        if (dto.deliveredAt() != null && dto.deliveredAt().isBefore(OffsetDateTime.now())) {
            receipt.setDeliveryDate(dto.deliveredAt(), user);
        }

        return InboundReceiptResponse.toResponse(receipts.save(receipt));
    }

    /**
     * Оновлення заголовка чернетки прибуткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @param dto екземпляр прибуткової накладної
     * @param principal користувач, що здійснює операцію оновлення чернетки
     * @return екземпляр оновленої чернетки прибуткової накладної з даними, що збережені у базі даних
     */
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

    /**
     * Отримання списку усіх прибуткових накладних підприємства.
     * @return список прибуткових накладних з даними, що збережені у базі даних
     */
    @Transactional(readOnly = true)
    public Page<InboundReceiptResponse> getReceiptList(
            String search,
            Pageable pageable
    ) {
        return receipts.findBySearch(search, pageable)
                .map(InboundReceiptResponse::toResponse);
    }

    /**
     * Отримання прибуткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @return екземпляр прибуткової накладної з даними, що збережені у базі даних
     */
    @Transactional(readOnly = true)
    public InboundReceiptResponse getReceipt(Long id) {
        return receipts.findById(id)
                .map(InboundReceiptResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Прибуткову накладну не знайдено."
                ));
    }

    /**
     * Видалення прибуткової накладної.
     * @param id унікальний ідентифікатор накладної
     */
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

        receiptItems.findAllByInboundReceipt_Id(id)
                .forEach(item -> {
                    receiptItems.delete(item);
                    receiptItems.flush();

                    batches.delete(item.getBatch());
                    batches.flush();
                });
        receipts.delete(receipt);
    }

    /**
     * Проведення прибуткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @param principal користувач, що здійснює операцію проведення прибуткової накладної
     * @return екземпляр прибуткової накладної з даними, що збережені у базі даних
     */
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
                        String.format("Термін придатності товару #%s не має бути раніше за сьогодні.", item.getBatch().getProduct().getSku())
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
        receipt.updateTotalSum(totalPriceWithVat, totalPriceWithoutVat, issuer);
        receipt.markAsCompleted(issuer);

        return InboundReceiptResponse.toResponse(receipt);
    }

    @Deprecated
    @Transactional(readOnly = true)
    public List<InboundReceiptResponse> getAllReceipts() {
        return receipts.findAll()
                .stream()
                .map(InboundReceiptResponse::toResponse)
                .toList();
    }
}