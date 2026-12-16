package org.ims.inventory.receipt.inbound.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.domain.Account;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра прибуткової накладної
 */
@Entity
@Table(name = "inbound_receipt")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InboundReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Size(max = 100)
    @NotNull @NotBlank
    @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№ '-]+")
    @Column(name = "title", length = 100, unique = true, nullable = false)
    private String title;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "current_status", nullable = false)
    private DocumentStatus currentStatus;

    @NotNull
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private Account createdBy;

    @NotNull
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private Account updatedBy;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_id", nullable = false)
    private Counterparty counterparty;

    @PastOrPresent
    @Column(name = "delivered_at")
    private OffsetDateTime deliveredAt;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_without_vat", precision = 12, scale = 2)
    private BigDecimal totalSumWithoutVat = BigDecimal.ZERO;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_with_vat", precision = 12, scale = 2)
    private BigDecimal totalSumWithVat = BigDecimal.ZERO;

    /**
     * Конструктор ініціалізації прибуткової накладної
     * @param title назва прибуткової накладної
     * @param status поточний статус формування документа (за замовчуванням - <code>DocumentStatus.DRAFT</code>)
     * @param counterparty контрагент, на основі якого реєструється прибуткова накладна (постачальник)
     * @param issuer користувач, що здійснює ініціалізацію прибуткової накладної
     */
    public InboundReceipt(
            String title,
            DocumentStatus status,
            Counterparty counterparty,
            Account issuer
    ) {
        this.title = title;
        this.currentStatus = status;
        this.counterparty = counterparty;

        setUserOnCreate(issuer);
        setUserOnUpdate(issuer);
    }

    /**
     * Змінює статус прибуткової накладної на <code>DocumentStatus.COMPLETED</code>
     * @param issuer користувач, що проводить операцію зміни статусу.
     */
    public void markAsCompleted(Account issuer) {
        this.currentStatus = DocumentStatus.COMPLETED;
        setUserOnUpdate(issuer);
    }

    /**
     * Змінює дату доставлення товарів за прибутковою накладною.
     * Дата фактичного отримання товару за прибутковою накладною не має бути в майбутньому.
     * @param deliveredAt дата доставлення товарів
     */
    public void setDeliveryDate(OffsetDateTime deliveredAt, Account issuer) {
        this.deliveredAt = deliveredAt;
        setUserOnUpdate(issuer);
    }

    /**
     * Оновлює загальні суми прибуткової накладної з та без урахування ПДВ.
     * @param totalSumWithVat сума доставлення з урахуванням ПДВ
     * @param totalSumWithoutVat сума доставлення без урахування ПДВ
     * @param issuer користувач, що проводить операцію оновлення суми
     */
    public void updateTotalSum(BigDecimal totalSumWithVat, BigDecimal totalSumWithoutVat, Account issuer) {
        this.totalSumWithVat = totalSumWithVat;
        this.totalSumWithoutVat = totalSumWithoutVat;
        this.setUserOnUpdate(issuer);
    }

    /**
     * Додає до загальної суми вартість товарної позиції з урахуванням та без урахування ПДВ.
     * @param priceWithoutVat загальна сума товару без урахування ПДВ
     * @param priceWithVat загальна сума товару з урахуванням ПДВ
     * @param issuer користувач, що проводить операцію оновлення сум
     */
    public void addToTotalSum(BigDecimal priceWithoutVat,
                              BigDecimal priceWithVat,
                              Account issuer) {
        this.totalSumWithoutVat = this.totalSumWithoutVat.add(priceWithoutVat);
        this.totalSumWithVat = this.totalSumWithVat.add(priceWithVat);
        setUserOnUpdate(issuer);
    }

    /**
     * Видаляє з загальної суми вартість товарної позиції з урахуванням та без урахування ПДВ.
     * @param priceWithoutVat загальна сума товару без урахування ПДВ
     * @param priceWithVat загальна сума товару з урахуванням ПДВ
     * @param issuer користувач, що проводить операцію оновлення сум
     */
    public void removeFromTotalSum(BigDecimal priceWithoutVat, BigDecimal priceWithVat, Account issuer) {
        this.totalSumWithoutVat = this.totalSumWithoutVat.subtract(priceWithoutVat);
        this.totalSumWithVat = this.totalSumWithVat.subtract(priceWithVat);
        this.setUserOnUpdate(issuer);
    }

    /**
     * Змінює заголовок прибуткової накладної.
     * @param title назва накладної
     * @param counterparty контрагент
     * @param deliveredAt дата та час доставлення
     * @param issuer користувач, що проводить операцію зміни заголовка
     */
    public void changeHeader(String title,
                             Counterparty counterparty,
                             OffsetDateTime deliveredAt,
                             Account issuer) {
        this.title = title;
        this.counterparty = counterparty;
        this.deliveredAt = deliveredAt;
        setUserOnUpdate(issuer);
    }

    /**
     * Встановлює користувача системи, що створює прибуткову накладну та час формування документа на поточний (з урахуванням часового поясу).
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
    public void setUserOnUpdate(Account user) {
        this.updatedBy = Objects.requireNonNull(user);
        this.updatedAt = OffsetDateTime.now();
    }
}