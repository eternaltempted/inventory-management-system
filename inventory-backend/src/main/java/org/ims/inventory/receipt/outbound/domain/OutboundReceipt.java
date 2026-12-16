package org.ims.inventory.receipt.outbound.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.enums.DeliveryStatus;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.domain.Account;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра видаткової накладної
 */
@Entity
@Table(name = "outbound_receipt")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboundReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 60)
    @NotNull @NotBlank
    @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№' -]+")
    @Column(name = "title", nullable = false, unique = true, length = 60)
    private String title;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "current_status")
    private DocumentStatus currentStatus = DocumentStatus.DRAFT;

    @NotNull
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private Account createdBy;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", nullable = false)
    private Account updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_id")
    private Counterparty counterparty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id")
    private Account courier;

    @PastOrPresent
    @Column(name = "delivered_at")
    private OffsetDateTime deliveredAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "delivery_status", nullable = false)
    private DeliveryStatus deliveryStatus;

    @Size(max = 100)
    @Column(name = "reason_of_failed_delivery", length = 100)
    private String reasonOfFailedDelivery;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_without_vat", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalSumWithoutVat = BigDecimal.ZERO;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_with_vat", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalSumWithVat = BigDecimal.ZERO;

    /**
     * Конструктор ініціалізації видаткової накладної
     * @param title назва видаткової накладної
     * @param status поточний статус формування документа (за замовчуванням - <code>DocumentStatus.DRAFT</code>)
     * @param counterparty контрагент, на основі якого реєструється видаткова накладна (постачальник)
     * @param issuer відповідальна особа за формування видаткової накладної
     */
    public OutboundReceipt(
            String title,
            DocumentStatus status,
            Counterparty counterparty,
            Account issuer
    ) {
        this.title = title;
        this.currentStatus = status;
        this.counterparty = counterparty;
        this.deliveryStatus = DeliveryStatus.PENDING;

        setUserOnCreate(issuer);
        setUserOnUpdate(issuer);
    }

    public void markCompleted(Account by) {
        this.currentStatus = DocumentStatus.COMPLETED;
        setUserOnUpdate(by);
    }

    public void markNotDelivered(String reasonOfFailedDelivery, Account by) {
        this.deliveryStatus = DeliveryStatus.NOT_DELIVERED;
        this.reasonOfFailedDelivery = reasonOfFailedDelivery;
        setUserOnUpdate(by);
    }

    public void assignCourier(Account courier, Account by) {
        this.courier = courier;
        this.deliveryStatus = DeliveryStatus.PENDING;
        setUserOnUpdate(by);
    }

    public void markDelivered(OffsetDateTime at, Account by) {
        this.deliveredAt = at;
        this.deliveryStatus = DeliveryStatus.DELIVERED;
        setUserOnUpdate(by);
    }

    public void addToTotalSum(BigDecimal priceWithoutVat,
                              BigDecimal priceWithVat,
                              Account issuer) {
        this.totalSumWithoutVat = this.totalSumWithoutVat.add(priceWithoutVat);
        this.totalSumWithVat = this.totalSumWithVat.add(priceWithVat);
        setUserOnUpdate(issuer);
    }

    public void removeFromTotalSum(BigDecimal priceWithoutVat, BigDecimal priceWithVat, Account issuer) {
        this.totalSumWithoutVat = this.totalSumWithoutVat.subtract(priceWithoutVat);
        this.totalSumWithVat = this.totalSumWithVat.subtract(priceWithVat);
        this.setUserOnUpdate(issuer);
    }

    public void updateTotals(BigDecimal withoutVat, BigDecimal withVat, Account issuer) {
        this.totalSumWithoutVat = withoutVat;
        this.totalSumWithVat = withVat;
        setUserOnUpdate(issuer);
    }

    /**
     * Оновлення заголовка видаткової накладної
     * @param title назва накладної
     * @param issuer користувач, що здійснює операцію оновлення
     */
    public void changeHeader(String title,
                             Account issuer) {
        this.title = title;
        setUserOnUpdate(issuer);
    }

    /**
     * Встановлює користувача системи, що створює видаткову накладну та час формування документа на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює накладну. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }

    /**
     * Встановлює користувача системи, що вносить зміни до накладної та встановлює час зміни документа на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що вносить зміни до накладної. Використання параметра null забороняється.
     */
    private void setUserOnUpdate(Account user) {
        this.updatedBy = Objects.requireNonNull(user);
        this.updatedAt = OffsetDateTime.now();
    }

}