package org.ims.inventory.receipt.outbound.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.stock.domain.ProductBatch;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Клас для створення екземпляра товару видаткової накладної
 */
@Entity
@Table(name = "outbound_receipt_item")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboundReceiptItem {

    @EmbeddedId
    private OutboundReceiptItemId id;

    @MapsId("outboundReceiptId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "outbound_receipt_id", nullable = false)
    private OutboundReceipt outboundReceipt;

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
     * Вкладений статичний екземпляр класу для створення складеного ключа
     * для кожного товару в видатковій накладній.
     */
    @Embeddable
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutboundReceiptItemId implements Serializable {
        private Long outboundReceiptId;
        private Long batchId;
    }

    /**
     * Конструктор ініціалізації товарної позиції видаткової накладної
     * @param outboundReceipt екземпляр видаткової накладної
     * @param batch екземпляр партії
     * @param qty кількість товару
     * @param unitPrice вартість товару за одиницю
     * @param priceWithoutVat ціна без урахування ПДВ
     * @param priceWithVat ціна з урахуванням ПДВ
     * @param rate відсоток ПДВ
     */
    public OutboundReceiptItem(
            OutboundReceipt outboundReceipt,
            ProductBatch batch,
            BigDecimal qty,
            BigDecimal unitPrice,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            VatRate rate
    ) {
        this.id = new OutboundReceiptItemId(
                outboundReceipt.getId(),
                batch.getId()
        );
        this.outboundReceipt = outboundReceipt;
        this.batch = batch;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.priceWithoutVat = priceWithoutVat;
        this.priceWithVat = priceWithVat;
        this.vatPercentage = rate;
    }
}
