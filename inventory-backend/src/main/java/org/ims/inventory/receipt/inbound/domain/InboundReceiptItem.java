package org.ims.inventory.receipt.inbound.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.stock.domain.ProductBatch;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Клас для створення екземпляра товару прибуткової накладної
 */
@Entity
@Table(name = "inbound_receipt_item")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InboundReceiptItem {

    @EmbeddedId
    private InboundReceiptItemId id;

    @MapsId("inboundReceiptId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inbound_receipt_id", nullable = false)
    private InboundReceipt inboundReceipt;

    @MapsId("batchId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private ProductBatch batch;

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
    @Column(name = "qty_accepted", nullable = false, precision = 12, scale = 3)
    private BigDecimal qtyAccepted;

    @NotNull @PositiveOrZero
    @Column(name = "qty_delivered", nullable = false, precision = 12, scale = 3)
    private BigDecimal qtyDelivered;

    @NotNull
    @Column(name = "qty_deviation", nullable = false, precision = 12, scale = 3)
    private BigDecimal qtyDeviation;

    @Size(max = 100)
    @Column(name = "reason_of_deviation", length = 100)
    private String reasonOfDeviation;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vat_percentage", nullable = false)
    private VatRate vatPercentage;

    /**
     * Вкладений статичний екземпляр класу для створення складеного ключа для кожного товару в прибутковій накладній.
     */
    @Embeddable
    @Getter
    @Setter
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InboundReceiptItemId implements Serializable {
        private Long inboundReceiptId;
        private Long batchId;
    }

    /**
     * Реєстрація товару на підприємстві з розрахунком кількості, відхилення між кількістю фактично прийнятого товару
     * та кількістю доставленого товару, і загальною вартістю товару за одиницю, загальну суму з урахуванням ПДВ та без.
     * @param receipt екземпляр прибуткової накладної
     * @param batch екземпляр партії товару
     * @param priceWithoutVat ціна без урахування ПДВ
     * @param priceWithVat ціна з урахуванням ПДВ
     * @param rate відсоток ПДВ
     * @param qtyAccepted кількість фактично прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @param qtyDeviation відхилення
     * @param reasonOfDeviation причина відхилення
     * @param unitPrice ціна за одиницю товару
     */
    public InboundReceiptItem(
            InboundReceipt receipt,
            ProductBatch batch,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            VatRate rate,
            BigDecimal qtyAccepted,
            BigDecimal qtyDelivered,
            BigDecimal qtyDeviation,
            String reasonOfDeviation,
            BigDecimal unitPrice
    ) {
        this.id = new InboundReceiptItemId(
                receipt.getId(),
                batch.getId()
        );
        this.inboundReceipt = receipt;
        this.batch = batch;
        this.priceWithoutVat = priceWithoutVat;
        this.priceWithVat = priceWithVat;
        this.vatPercentage = rate;
        this.qtyAccepted = qtyAccepted;
        this.qtyDelivered = qtyDelivered;
        this.qtyDeviation = qtyDeviation;
        this.reasonOfDeviation = reasonOfDeviation;
        this.unitPrice = unitPrice;
    }
}


