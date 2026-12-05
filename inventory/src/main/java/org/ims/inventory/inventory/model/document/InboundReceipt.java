package org.ims.inventory.inventory.model.document;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.user.model.Counterparty;
import org.ims.inventory.user.model.Account;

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

    @NotNull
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
     */
    public InboundReceipt(
            String title,
            DocumentStatus status,
            Counterparty counterparty,
            BigDecimal totalSumWithoutVat,
            BigDecimal totalSumWithVat,
            Account issuer
    ) {
        this.title = title;
        this.currentStatus = status;
        this.counterparty = counterparty;
        this.totalSumWithoutVat = totalSumWithoutVat;
        this.totalSumWithVat = totalSumWithVat;

        setUserOnCreate(issuer);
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
     * Змінює статус прибуткової накладної на <code>DocumentStatus.DRAFT</code>
     * @param issuer користувач, що проводить операцію зміни статусу.
     */
    public void markAsDraft(Account issuer) {
        this.currentStatus = DocumentStatus.DRAFT;
        setUserOnUpdate(issuer);
    }

    /**
     * Змінює статус прибуткової накладної на <code>DocumentStatus.CANCELLED</code>
     * @param issuer користувач, що проводить операцію зміни статусу.
     */
    public void markAsCancelled(Account issuer) {
        this.currentStatus = DocumentStatus.CANCELLED;
        setUserOnUpdate(issuer);
    }

    /**
     * Оновлює загальні суми прибуткової накладної з та без урахування ПДВ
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
     * Метод для підтвердження доставлення партії товарів прибуткової накладної.
     * @param dateTime дата доставлення партії товарів прибуткової накладної постачальником
     * @param supplier постачальник, що здійснює доставлення продукції
     */
//    public void confirmDelivery(
//            OffsetDateTime dateTime,
//            Counterparty supplier,
//            Account issuer
//    ) {
//        Validator.validateObject(dateTime, "Дата та час доставки");
//        Validator.validateObject(supplier, "Постачальник");
//        Validator.validateObject(issuer, "Користувач системи");
//
//        if (!Validator.hasRole(issuer.getActor(), Role.MANAGER)) {
//            throw new SecurityException(
//                    "Помилка: Немає доступу для виконання цієї операції."
//            );
//        }
//
//        if (currentStatus == DocumentStatus.CANCELLED) {
//            throw new IllegalStateException(
//                    "Помилка: Прибуткова накладна не може бути зареєстрована знову, оскільки реєстрація була скасована."
//            );
//        }
//
//        if (deliveredAt != null && currentStatus == DocumentStatus.COMPLETED) {
//            throw new IllegalStateException(
//                    "Помилка: Прибуткова накладна вже зареєстрована."
//            );
//        }
//
//        if (dateTime.isAfter(OffsetDateTime.now())) {
//            throw new IllegalArgumentException(
//                    "Помилка: Дата доставки не може бути в майбутньому."
//            );
//        }
//
//        deliveredAt = dateTime;
//        currentStatus = DocumentStatus.COMPLETED;
//
//        setUserOnUpdate(issuer);
//    }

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