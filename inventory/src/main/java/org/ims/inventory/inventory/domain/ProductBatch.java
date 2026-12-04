package org.ims.inventory.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.common.util.Validator;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземплярів партії конкретного товару,
 * що було відвантажено на підприємстві
 */
@Entity
@Table(name = "product_batch")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private Account createdBy;

    /**
     * Створює партію продукції під час одного надходження конкретного товару.
     * Дозволяється безліч партій на один товар.
     * @param product товар, що реєструється в партії
     * @param expiryDate термін придатності товару в конкретній партії
     * @param actor актор, що проводить реєстрацію партії продукції
     */
    public ProductBatch(Product product, LocalDate expiryDate, Account actor) {
        this.product = Objects.requireNonNull(product);
        updateExpiryDate(expiryDate);
        setUserOnCreate(actor);
    }

    /**
     * Оновлення терміну придатності партії конкретного товару, що надійшов до складу.
     * @param date термін придатності партії товару
     */
    public void updateExpiryDate(LocalDate date) {
//        Validator.validateObject(date, "Термін придатності партії товару");
//
//        if (date.isBefore(LocalDate.now())) {
//            throw new IllegalArgumentException(
//                    "Помилка: Термін придатності не може бути встановлено на минулу дату."
//            );
//        }

        this.expiryDate = date;
    }

    /**
     * Встановлює користувача системи, що створює партію продукту та час реєстрації партії на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює партію продукту. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }
}
