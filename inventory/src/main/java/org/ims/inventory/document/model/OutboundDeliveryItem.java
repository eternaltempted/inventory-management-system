package org.ims.inventory.document;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.ims.inventory.common.model.VatRate;
import org.ims.inventory.inventory.ProductBatch;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.common.util.VatCalculator;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Клас для створення екземпляра товару видаткової накладної
 */
@Entity
@Table(name = "outbound_delivery_item")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboundDeliveryItem {

    @EmbeddedId
    private OutboundDeliveryItemId id;

    @MapsId("outboundDeliveryId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "outbound_delivery_id", nullable = false)
    private OutboundDelivery outboundDelivery;

    @MapsId("batchId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private ProductBatch batch;

    @NotNull @PositiveOrZero
    @Column(name = "qty", nullable = false, precision = 12, scale = 3)
    private BigDecimal qty;

    @NotNull @PositiveOrZero
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @NotNull @PositiveOrZero
    @Column(name = "price_without_vat", nullable = false, precision = 12, scale = 2)
    private BigDecimal priceWithoutVat;

    @NotNull @PositiveOrZero
    @Column(name = "price_with_vat", nullable = false, precision = 12, scale = 2)
    private BigDecimal priceWithVat;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vat_percentage", nullable = false)
    private VatRate vatPercentage;

    /**
     * Вкладений статичний екземпляр класу для створення складеного ключа для кожного товару в видатковій накладній.
     */
    @Embeddable
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    static class OutboundDeliveryItemId implements Serializable {
        private Long outboundDeliveryId;
        private Long batchId;
    }

    /**
     * Конструктор ініціалізації товару у видатковій накладній.
     * @param deliveryNote видаткова накладна
     * @param batch партія товару (пов'язана із конкретним товаром)
     * @param rate відсоток ПДВ до конкретного товару
     * @param unitPrice вартість товару за одиницю
     */
    public OutboundDeliveryItem(
            OutboundDelivery deliveryNote,
            ProductBatch batch,
            VatRate rate,
            BigDecimal qty,
            BigDecimal unitPrice
    ) {
        Validator.validateObject(deliveryNote, "Видаткова накладна");
        Validator.validateObject(batch, "Партія товару");
        Validator.validateObject(rate, "Відсоток ПДВ");
        Validator.validateDigit(qty);
        Validator.validateDigit(unitPrice);

        this.outboundDelivery = deliveryNote;
        this.batch = batch;
        this.qty = qty;
        this.vatPercentage = rate;

        performItemRegistration(unitPrice);
    }

    /**
     * Реєстрація товару в видатковій накладній
     * @param unitPrice ціна за одиницю товару
     */
    private void performItemRegistration(BigDecimal unitPrice) {
        updateQtyAndPricing(unitPrice, qty);
    }

    /**
     * Централізований метод для оновлення взаємопов'язаних даних загальної кількості, ціни за одиницю та загальну суму товару з урахуванням ПДВ.
     * @param unitPrice ціна за одиницю товару
     * @param qty кількість товару
     */
    private void updateQtyAndPricing(BigDecimal unitPrice, BigDecimal qty) {
        Validator.validateDigit(unitPrice);
        Validator.validateDigit(qty);

        updateTotalSum(unitPrice, qty);
        updateUnitPrice(unitPrice);
        updateTotalQty(unitPrice);
    }

    /**
     * Оновлення ціни товару за одиницю.
     * @param price ціна товару за одиницю
     */
    private void updateUnitPrice(BigDecimal price) {
        this.unitPrice = price;
    }

    /**
     * Оновлення загальної кількості товару.
     * @param qty кількість товару
     */
    private void updateTotalQty(BigDecimal qty) {
        this.qty = qty;
    }

    /**
     * Оновлення загальної вартості товару за формулою: <code>вартість за од. * кількість фактично прийнятого товару</code>.
     * @param unitPrice поточна вартість товару за одиницю
     */
    private void updateTotalSum(BigDecimal unitPrice, BigDecimal qty) {
        Validator.validateDigit(unitPrice);
        Validator.validateDigit(qty);

        this.priceWithoutVat = unitPrice.multiply(qty);
        this.priceWithVat = VatCalculator.calculate(
                this.priceWithoutVat,
                this.vatPercentage.getRate()
        );
    }
}
