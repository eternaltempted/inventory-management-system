package org.ims.inventory.receipt.outbound.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.stock.domain.ProductBatch;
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

    @NotNull @PositiveOrZero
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
    public static class OutboundDeliveryItemId implements Serializable {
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
            BigDecimal qty,
            BigDecimal unitPrice,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            VatRate rate
    ) {
        this.outboundDelivery = deliveryNote;
        this.batch = batch;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.priceWithoutVat = priceWithoutVat;
        this.priceWithVat = priceWithVat;
        this.vatPercentage = rate;
    }

    /**
     * Централізований метод для оновлення взаємопов'язаних даних загальної кількості, ціни за одиницю та загальну суму товару з урахуванням ПДВ.
     * @param unitPrice ціна за одиницю товару
     * @param qty кількість товару
     */
    private void updateQtyAndPricing(BigDecimal unitPrice, BigDecimal qty) {
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.priceWithoutVat = unitPrice.multiply(qty);
        this.priceWithVat = VatCalculator.calculate(priceWithoutVat, this.vatPercentage.getRate());
    }

    /**
     * Змінює кількість товару видаткової накладної
     * @param newQty нова кількість товару
     */
    public void changeQty(BigDecimal newQty) {
        updateQtyAndPricing(this.unitPrice, newQty);
    }

    /**
     * Змінює ціну товару видаткової накладної
     * @param newPrice нова ціна за одиницю товару
     */
    public void changeUnitPrice(BigDecimal newPrice) {
        updateQtyAndPricing(newPrice, this.qty);
    }
}
