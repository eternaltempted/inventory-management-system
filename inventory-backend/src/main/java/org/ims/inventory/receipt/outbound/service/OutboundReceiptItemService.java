package org.ims.inventory.receipt.outbound.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.InsufficientQuantityException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.repository.VatRateRepository;
import org.ims.inventory.common.util.VatCalculator;
import org.ims.inventory.receipt.outbound.domain.OutboundReceipt;
import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem;
import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.OutboundReceiptItemRequest;
import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.OutboundReceiptItemResponse;
import org.ims.inventory.receipt.outbound.repository.OutboundReceiptItemRepository;
import org.ims.inventory.receipt.outbound.repository.OutboundReceiptRepository;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.stock.domain.Inventory;
import org.ims.inventory.stock.domain.ProductBatch;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Клас-сервіс для керування товарними позиціями видаткових накладних підприємства.
 * Використовується REST-контролером <code>OutboundReceiptItemController</code> для доступу до бази даних
 * для отримання інформації з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@Validated
@RequiredArgsConstructor
public class OutboundReceiptItemService {

    private final OutboundReceiptRepository receipts;
    private final OutboundReceiptItemRepository items;
    private final ProductBatchRepository batches;
    private final AccountRepository accounts;
    private final VatRateRepository rates;
    private final InventoryRepository inventory;

    /**
     * Додавання товарної позиції до видаткової накладної.
     * @param receiptId унікальний ідентифікатор видаткової накладної
     * @param dto екземпляр товарної позиції
     * @param principal користувач, що здійснює операцію створення видаткової накладної
     * @return екземпляр товарної позиції з даними, що зберігаються в базі даних
     */
    @Transactional
    public OutboundReceiptItemResponse addItem(
            Long receiptId,
            OutboundReceiptItemRequest dto,
            AccountPrincipal principal
    ) {
        OutboundReceipt receipt = receipts.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Додавати товари можна лише до чернетки."
            );
        }

        ProductBatch batch = batches.findById(dto.batchId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Партії продукції не знайдено."
                ));

        Inventory inv = inventory.findByBatchId(batch.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Інвентаризаційного запису партії продукції не знайдено."
                ));

        if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleViolationException(
                    "Термін придатності товару вибув, товар неможливо відвантажити. Будь ласка, виконайте операцію списання."
            );
        }

        if (items.existsById(new OutboundReceiptItem.OutboundReceiptItemId(receiptId, batch.getId()))) {
            throw new BusinessRuleViolationException(
                    "Ця партія вже є в накладній. Змініть кількість у рядку."
            );
        }

        if (inv.getQty().compareTo(dto.qty()) < 0) {
            throw new InsufficientQuantityException(
                    "Недостатньо товару на складі для цієї партії."
            );
        }

        VatRate vatPercentage = rates.findById(dto.vatPercentage())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Відсоток ПДВ (%s) не знайдено.", dto.vatPercentage())
                ));

        BigDecimal rate = vatPercentage.getRate();

        BigDecimal qty = dto.qty();
        BigDecimal price = batch.getProduct().getUnitPrice();

        BigDecimal priceWithoutVat = qty.multiply(price).setScale(2, RoundingMode.HALF_UP);
        BigDecimal priceWithVat = VatCalculator.calculate(priceWithoutVat, rate);

        OutboundReceiptItem item = new OutboundReceiptItem(
                receipt,
                batch,
                qty,
                price,
                priceWithoutVat,
                priceWithVat,
                vatPercentage
        );

        Account user = accounts.getReferenceById(principal.getAccountId());

        receipt.addToTotalSum(priceWithoutVat, priceWithVat, user);

        return OutboundReceiptItemResponse.toResponse(items.save(item), rate);
    }

    /**
     * Отримання товарної позиції видаткової накладної.
     * @param id унікальний ідентифікатор товарної позиції
     * @return екземпляр товарної позиції з даними, що зберігаються в базі даних
     */
    @Transactional(readOnly = true)
    public OutboundReceiptItemResponse getItem(OutboundReceiptItem.OutboundReceiptItemId id) {
        return items.findById(id)
                .map(item -> OutboundReceiptItemResponse.toResponse(item,
                        item.getVatPercentage().getRate())
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Позицію видаткової накладної не знайдено."
                ));
    }

    /**
     * Отримання товарних позицій видаткової накладної.
     * @param receiptId унікальний ідентифікатор накладної
     * @return список товарних позицій з даними, що зберігаються в базі даних
     */
    @Transactional(readOnly = true)
    public List<OutboundReceiptItemResponse> getItems(
            Long receiptId
    ) {
        return items.findAllByOutboundReceipt_Id(receiptId)
                .stream()
                .map(item -> OutboundReceiptItemResponse
                        .toResponse(item, item.getVatPercentage().getRate()))
                .toList();
    }

    /**
     * Видалення товарної позиції видаткової накладної
     * @param receiptId унікальний ідентифікатор накладної
     * @param batchId унікальний ідентифікатор партії товарної позиції
     * @param principal користувач, що здійснює операцію створення видаткової накладної
     */
    @Transactional
    public void removeItem(
            Long receiptId, Long batchId,
            AccountPrincipal principal

    ) {

        Account user = accounts.getReferenceById(principal.getAccountId());

        OutboundReceiptItem.OutboundReceiptItemId id = new OutboundReceiptItem.OutboundReceiptItemId(receiptId, batchId);

        OutboundReceipt outboundReceipt = receipts.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткової накладної не знайдено."
                ));

        OutboundReceiptItem item = items.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Позиції видаткової накладної (#%s) не знайдено.", id)
                ));

        if (item.getOutboundReceipt().getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Видалення позиції можливе лише під час формування видаткової накладної"
            );
        }

        outboundReceipt.removeFromTotalSum(
                item.getPriceWithoutVat(),
                item.getPriceWithVat(),
                user
        );

        items.delete(item);
    }

}
