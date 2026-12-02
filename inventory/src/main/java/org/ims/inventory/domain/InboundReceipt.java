package org.ims.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.util.Validator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра прибуткової накладної
 */
@Entity
@Table(name = "inbound_receipt")
@Getter @NoArgsConstructor
public class InboundReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Size(max = 100)
    @NotNull @NotBlank
    @Column(name = "title", length = 100, nullable = false)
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
    private WarehouseActor createdBy;

    @NotNull
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private WarehouseActor updatedBy;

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
    private BigDecimal totalSumWithoutVat;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_with_vat", precision = 12, scale = 2)
    private BigDecimal totalSumWithVat;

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
            WarehouseActor issuer
    ) {
        Validator.validateString(title, "Назва прибуткової накладної");
        Validator.validateObject(status, "Статус прибуткової накладної");
        Validator.validateObject(counterparty, "Контрагент");

        this.title = title;
        this.currentStatus = status;
        this.counterparty = counterparty;

        setActorOnCreate(issuer);
    }

    /**
     * Метод для підтвердження доставлення партії товарів прибуткової накладної.
     * @param dateTime дата доставлення партії товарів прибуткової накладної постачальником
     */
    public void confirmDelivery(OffsetDateTime dateTime) {
        if (currentStatus == DocumentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Помилка: Прибуткова накладна не може бути зареєстрована знову, оскільки реєстрація була скасована."
            );
        }

        if (deliveredAt != null && currentStatus == DocumentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Помилка: Прибуткова накладна вже зареєстрована."
            );
        }

        if (dateTime.isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException(
                    "Помилка: Дата доставки не може бути в майбутньому."
            );
        }

        deliveredAt = dateTime;
        currentStatus = DocumentStatus.COMPLETED;
    }

    /**
     * Метод для розрахунку суми доставлення прибуткової накладної з урахуванням ПДВ.
     * @param amount сума доставлення згідно з документом прибуткової накладної
     * @param vatPercentage відсоток ПДВ (стандарт - 0%, 7%, 14%, 20%)
     */
    public void updateTotalSum(BigDecimal amount, BigDecimal vatPercentage) {

        Validator.validateObject(amount, "Сума");
        Validator.validateObject(vatPercentage, "Відсоток ПДВ");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Помилка: Загальна сума прибуткової накладної повинна бути більшою або дорівнювати нулю."
            );
        }

        if (vatPercentage.signum() == -1 && vatPercentage.compareTo(new BigDecimal(100)) > 0) {
            throw new IllegalArgumentException(
                    "Помилка: Відсоток ПДВ має бути в діапазоні від 0 до 100."
            );
        }

        BigDecimal vat = amount
                .multiply(vatPercentage)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        this.totalSumWithoutVat = amount;
        this.totalSumWithVat = amount.add(vat);
    }

    /**
     * Встановлює користувача системи, що створює прибуткову накладну та час формування документа на поточний (з урахуванням часового поясу).
     * @param actor користувач системи, що створює накладну. Використання параметра null забороняється.
     */
    private void setActorOnCreate(WarehouseActor actor) {
        this.createdBy = Objects.requireNonNull(actor);
        this.createdAt = OffsetDateTime.now();
    }

    /**
     * Встановлює користувача системи, що вносить зміни до накладної та встановлює час зміни документа на поточний (з урахуванням часового поясу).
     * @param actor користувач системи, що вносить зміни до накладної. Використання параметра null забороняється.
     */
    public void setActorOnUpdate(WarehouseActor actor) {
        this.updatedBy = Objects.requireNonNull(actor);
        this.updatedAt = OffsetDateTime.now();
    }
}