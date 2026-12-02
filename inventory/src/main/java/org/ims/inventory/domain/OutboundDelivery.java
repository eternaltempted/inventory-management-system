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
 * Клас для створення екземпляра видаткової накладної
 */
@Entity
@Table(name = "outbound_delivery")
@Getter @NoArgsConstructor
public class OutboundDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 60)
    @NotNull @NotBlank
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
    private WarehouseActor createdBy;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", nullable = false)
    private WarehouseActor updatedBy;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_id", nullable = false)
    private Counterparty counterparty;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id")
    private WarehouseActor courier;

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
    private BigDecimal totalSumWithoutVat;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_sum_with_vat", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalSumWithVat;

    /**
     * Конструктор ініціалізації видаткової накладної
     * @param title назва видаткової накладної
     * @param status поточний статус формування документа (за замовчуванням - <code>DocumentStatus.DRAFT</code>)
     * @param counterparty контрагент, на основі якого реєструється видаткова накладна (постачальник)
     * @param issuer відповідальна особа за формування видаткової накладної
     */
    public OutboundDelivery(
            String title,
            DocumentStatus status,
            Counterparty counterparty,
            WarehouseActor issuer
    ) {
        Validator.validateString(title, "Назва видаткової накладної");
        Validator.validateObject(status, "Статус документа видаткової накладної");
        Validator.validateObject(counterparty, "Контрагент");

        this.title = title;
        this.currentStatus = status;
        this.counterparty = counterparty;

        setActorOnCreate(issuer);
        setActorOnUpdate(issuer);
    }

    /**
     * Встановлення успішного статусу проведення документа видаткової накладної.
     * @param issuer відповідальна особа за формування документа
     */
    public void completeDocument(WarehouseActor issuer) {
        Validator.validateObject(issuer, "Ініціатор");

        if (this.currentStatus != DocumentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Помилка: Неможливо провести документ у поточному статусі."
            );
        }

        if (!Validator.hasRole(issuer, Role.MANAGER)) {
            throw new SecurityException(
                    "Помилка: Немає доступу для виконання цієї операції."
            );
        }

        this.currentStatus = DocumentStatus.COMPLETED;
        setActorOnUpdate(issuer);
    }

    /**
     * Призначення видаткової накладної кур'єру, що зареєстрований в системі.
     * Після призначення накладної кур'єру, статус доставки встановлюється на <code>PENDING</code> та очікується, допоки кур'єр не доставить товар.
     * @param courier кур'єр, якому призначається доставка
     * @param issuer ініціатор події призначення (зазвичай, менеджер чи адміністратор системи)
     */
    public void assignToCourier(WarehouseActor courier, WarehouseActor issuer) {
        Validator.validateObject(courier, "Кур'єр");
        Validator.validateObject(issuer, "Ініціатор");

        if (!Validator.hasRole(issuer, Role.ADMINISTRATOR) && !Validator.hasRole(issuer, Role.MANAGER)) {
            throw new SecurityException(
                    "Помилка: Недостатньо прав для виконання цього методу."
            );
        }

        if (this.courier == courier || this.courier != null) {
            throw new IllegalStateException(
                    "Помилка: Доставка видатковою накладною вже була призначена цьому кур'єру."
            );
        }

        if (!Validator.hasRole(courier, Role.COURIER)) {
            throw new IllegalArgumentException(
                    "Помилка: Користувач повинен мати роль кур'єра для призначення доставки."
            );
        }

        this.courier = courier;
        this.deliveryStatus = DeliveryStatus.PENDING;
        setActorOnUpdate(issuer);
    }

    /**
     * Завершення процесу доставлення товару за видатковою накладною.
     * Встановлює статус доставлення на <code>COMPLETED</code> та вносить зміни до чинної видаткової накладної.
     * @param courier кур'єр, що доставляє товар
     */
    public void completeDeliveryProcess(WarehouseActor courier) {
        Validator.validateObject(courier, "Кур'єр");

        if (this.currentStatus == DocumentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Помилка: Видаткову накладну не було проведено та подальша зміна її статусу неможлива."
            );
        }

        if (this.deliveryStatus == DeliveryStatus.DELIVERED) {
            throw new IllegalStateException(
                    "Помилка: Видаткову накладну вже було доставлено."
            );
        }

        if (this.deliveryStatus != DeliveryStatus.PENDING) {
            throw new IllegalStateException(
                    "Помилка: Доставка не перебуває в очікуванні."
            );
        }

        if (!Validator.hasRole(courier, Role.COURIER)) {
            throw new IllegalArgumentException(
                    "Помилка: Користувач повинен мати роль кур'єра для зміни статусу доставки."
            );
        }

        if (this.courier == null || !Objects.equals(this.courier.getId(), courier.getId())) {
            throw new IllegalStateException(
                    "Помилка: Зміна статусу доставки доступна конкретному кур'єру, якому було призначено доставку."
            );
        }

        this.deliveredAt = OffsetDateTime.now();
        this.deliveryStatus = DeliveryStatus.DELIVERED;
        setActorOnUpdate(courier);
    }

    /**
     * Скасовує процес доставлення товару з визначенням причини неможливості доставити товар за наявною видатковою накладною.
     * @param courier кур'єр, що доставляє товар
     * @param reasonOfFailedDelivery причина неможливості доставити товар
     */
    public void cancelDeliveryProcess(WarehouseActor courier, String reasonOfFailedDelivery) {
        Validator.validateObject(courier, "Кур'єр");
        Validator.validateString(reasonOfFailedDelivery, "Причина неможливості доставити товар");

        if (this.deliveryStatus != DeliveryStatus.PENDING) {
            throw new IllegalStateException(
                    "Помилка: Доставка не перебуває в очікуванні."
            );
        }

        if (!Validator.hasRole(courier, Role.COURIER)) {
            throw new IllegalArgumentException(
                    "Помилка: Користувач повинен мати роль кур'єра для зміни статусу доставки."
            );
        }

        if (this.courier == null || !Objects.equals(this.courier.getId(), courier.getId())) {
            throw new IllegalStateException(
                    "Помилка: Зміна статусу доставки доступна конкретному кур'єру, якому було призначено доставку."
            );
        }

        this.deliveryStatus = DeliveryStatus.NOT_DELIVERED;
        this.reasonOfFailedDelivery = reasonOfFailedDelivery;

        setActorOnUpdate(courier);
    }

    /**
     * Метод для розрахунку суми доставлення видаткової накладної з урахуванням ПДВ.
     * @param amount сума доставлення згідно з документом видаткової накладної
     * @param vatPercentage відсоток ПДВ (стандарт - 0%, 7%, 14%, 20%)
     */
    public void updateTotalSum(BigDecimal amount, BigDecimal vatPercentage) {

        Validator.validateObject(amount, "Сума");
        Validator.validateObject(vatPercentage, "Відсоток ПДВ");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Помилка: Загальна сума видаткової накладної повинна бути більшою або дорівнювати нулю."
            );
        }

        if (vatPercentage.signum() == -1 || vatPercentage.compareTo(new BigDecimal(100)) > 0) {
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
     * Встановлює користувача системи, що створює видаткову накладну та час формування документа на поточний (з урахуванням часового поясу).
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