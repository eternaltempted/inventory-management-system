package org.ims.inventory.receipt.inbound.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO;
import org.ims.inventory.catalog.domain.Product;
import org.ims.inventory.stock.domain.ProductBatch;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.common.repository.VatRateRepository;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.common.util.VatCalculator;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptItemRepository;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptRepository;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/**
 * Клас-сервіс для керування товарними позиціями прибуткових накладних підприємства.
 * Використовується REST-контролером <code>InboundReceiptItemController</code> для доступу до бази даних
 * для отримання інформації з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@Validated
@RequiredArgsConstructor
public class InboundReceiptItemService {

    private final InboundReceiptRepository receipts;
    private final ProductRepository products;
    private final ProductBatchRepository batches;
    private final AccountRepository accounts;
    private final VatRateRepository rates;
    private final InboundReceiptItemRepository receiptItems;

    /**
     * Додавання товарної позиції до прибуткової накладної.
     * @param receiptId унікальний ідентифікатор прибуткової накладної
     * @param dto екземпляр товарної позиції
     * @param principal користувач, що здійснює операцію створення прибуткової накладної
     * @return екземпляр товарної позиції з даними, що зберігаються в базі даних
     */
    @Transactional
    public InboundReceiptDTO.InboundReceiptItemResponse addItem(
            Long receiptId,
            InboundReceiptDTO.InboundReceiptItemRequest dto,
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

        if (!product.requiresExpiryControl() && dto.expiryDate() != null) {
                throw new BusinessRuleViolationException(
                        "Товарна позиція не потребує контролю терміну придатності."
                );
        }

        if (product.requiresExpiryControl() && dto.expiryDate() == null) {
            throw new BusinessRuleViolationException(
                    "Товар не можна зареєструвати, оскільки він потребує контролю терміну придатності."
            );
        } 

        if (batches.existsByProduct_IdAndBatchNumber(
                product.getId(),
                dto.batchNumber()
        )) {
            throw new BusinessRuleViolationException(
                    "Товар із таким номером партії вже існує."
            );
        }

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
                    "Причина відхилення кількості фактично отриманого товару обов'язкова."
            );
        }

        BigDecimal price = product.getUnitPrice();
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
                price
        );

        receipt.addToTotalSum(priceWithoutVat, priceWithVat, issuer);
        return InboundReceiptDTO.InboundReceiptItemResponse.toResponse(receiptItems.save(item), rate);
    }

    /**
     * Отримання товарної позиції прибуткової накладної.
     * @param id унікальний ідентифікатор товарної позиції
     * @return екземпляр товарної позиції з даними, що зберігаються в базі даних
     */
    @Transactional(readOnly = true)
    public InboundReceiptDTO.InboundReceiptItemResponse getItem(InboundReceiptItem.InboundReceiptItemId id) {
        return receiptItems.findById(id)
                .map(item -> InboundReceiptDTO.InboundReceiptItemResponse.toResponse(item, item.getVatPercentage().getRate()))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Позицію прибуткової накладної не знайдено."
                ));
    }

    /**
     * Отримання товарних позицій прибуткової накладної.
     * @param receiptId унікальний ідентифікатор накладної
     * @return список товарних позицій з даними, що зберігаються в базі даних
     */
    @Transactional(readOnly = true)
    public List<InboundReceiptDTO.InboundReceiptItemResponse> getItems(
            Long receiptId
    ) {
        return receiptItems.findAllByInboundReceipt_Id(receiptId)
                .stream()
                .map(item -> InboundReceiptDTO.InboundReceiptItemResponse
                        .toResponse(item, item.getVatPercentage().getRate()))
                .toList();
    }

    /**
     * Видалення товарної позиції прибуткової накладної
     * @param receiptId унікальний ідентифікатор накладної
     * @param batchId унікальний ідентифікатор партії товарної позиції
     * @param principal користувач, що здійснює операцію створення прибуткової накладної
     */
    @Transactional
    public void removeItem(
            Long receiptId, Long batchId,
            AccountPrincipal principal
    ) {

        InboundReceiptItem.InboundReceiptItemId id = new InboundReceiptItem.InboundReceiptItemId(receiptId, batchId);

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
        receipt.removeFromTotalSum(item.getPriceWithoutVat(), item.getPriceWithVat(), user);

        receiptItems.delete(item);
        receiptItems.flush();

        batches.delete(batch);
        batches.flush();
    }
}
