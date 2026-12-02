package org.ims.inventory.domain.document.inbound;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.domain.VatRate;
import org.ims.inventory.domain.inventory.ProductBatch;
import org.ims.inventory.util.Validator;
import org.ims.inventory.util.VatCalculator;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Клас для створення екземпляра товару прибуткової накладної
 */
@Entity
@Table(name = "inbound_receipt_item")
@Getter @NoArgsConstructor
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

    @NotNull @PositiveOrZero
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vat_percentage", nullable = false)
    private VatRate vatPercentage;

    /**
     * Вкладений статичний екземпляр класу для створення складеного ключа для кожного товару в прибутковій накладній.
     */
    @Embeddable
    @EqualsAndHashCode
    @NoArgsConstructor @AllArgsConstructor
    static class InboundReceiptItemId implements Serializable {
        private Long inboundReceiptId;
        private Long batchId;
    }

    /**
     * Конструктор ініціалізації товару у видатковій накладній.
     * @param qtyAccepted кількість фактично прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @param unitPrice вартість товару за одиницю
     */
    public InboundReceiptItem(
            InboundReceipt receipt,
            ProductBatch batch,
            VatRate rate,
            BigDecimal qtyAccepted,
            BigDecimal qtyDelivered,
            BigDecimal unitPrice
    ) {
        Validator.validateDigit(qtyAccepted);
        Validator.validateDigit(qtyDelivered);
        Validator.validateDigit(unitPrice);

        this.inboundReceipt = receipt;
        this.batch = batch;
        this.vatPercentage = rate;

        performItemRegistration(qtyAccepted, qtyDelivered, unitPrice);
    }

    /**
     * Реєстрація товару на підприємстві з розрахунком кількості, відхилення між кількістю фактично прийнятого товару
     * та кількістю доставленого товару, і загальною вартістю товару за одиницю, загальну суму з урахуванням ПДВ та без.
     * @param qtyAccepted кількість фактично прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @param price вартість товару за одиницю
     */
    private void performItemRegistration(BigDecimal qtyAccepted, BigDecimal qtyDelivered, BigDecimal price) {
        Validator.validateObject(qtyAccepted, "Фактична кількість прийнятого товару");
        Validator.validateObject(qtyDelivered, "Кількість доставленого товару");

        this.qtyAccepted = qtyAccepted;
        this.qtyDelivered = qtyDelivered;
        this.qtyDeviation = qtyAccepted.subtract(qtyDelivered);

        updateUnitPrice(price);
    }

    /**
     * Погодження відхилення від кількості прийнятих товарів підприємством та кількості доставлених товарів до підприємства.
     * @param reasonOfDeviation причина відхилення.
     * Зазвичай в причині вказується відхилення через механічне пошкодження товару під час його переміщення на території підприємства
     * або під час доставлення партії товару.
     */
    public void approveQuantityDeviation (
            String reasonOfDeviation
    ) {
        if (!Validator.hasDeviation(this.qtyAccepted, this.qtyDelivered)) {
            throw new IllegalStateException("Помилка: Відсутнє відхилення між прийнятою та доставленою кількістю.");
        }

        Validator.validateString(reasonOfDeviation, "Причина відхилення");
        this.reasonOfDeviation = reasonOfDeviation;
    }

    /**
     * Оновлення ціни товару за одиницю та загальної суми вартості товару.
     * @param price ціна товару за одиницю
     */
    public void updateUnitPrice(BigDecimal price) {
        Validator.validateDigit(price);
        Validator.validateObject(this.qtyAccepted, "Фактична кількість прийнятого товару");

        updateTotalSum(price, this.qtyAccepted);
        this.unitPrice = price;
    }

    /**
     * Оновлення загальної вартості товару за формулою: <code>вартість за од. * кількість фактично прийнятого товару</code>.
     * @param unitPrice поточна вартість товару за одиницю
     * @param qtyAccepted фактична кількість прийнятого товару
     */
    private void updateTotalSum(BigDecimal unitPrice, BigDecimal qtyAccepted) {
        Validator.validateDigit(unitPrice);
        Validator.validateObject(qtyAccepted, "Фактична вартість прийнятого товару");

        this.priceWithoutVat = unitPrice.multiply(qtyAccepted);
        this.priceWithVat = VatCalculator.calculate(
                this.priceWithoutVat,
                this.vatPercentage.getRate()
        );
    }
}


