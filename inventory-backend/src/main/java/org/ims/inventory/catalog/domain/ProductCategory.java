package org.ims.inventory.catalog.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ims.inventory.user.domain.Account;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра категорії товару та інформації про неї.
 */
@Entity
@Table(name = "product_category")
@Getter @Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    @Setter(AccessLevel.NONE)
    private Integer id;

    @Size(max = 60)
    @NotBlank
    @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ ']+")
    @Column(name = "title", nullable = false, length = 60)
    private String title;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Account createdBy;

    /**
     * Конструктор ініціалізації екземпляра категорії продукту з вказанням назви категорії та аудиту (створення) користувача системи.
     * @param title назва категорії продукту
     * @param user актор, що створює категорію продукту
     */
    public ProductCategory(String title, Account user) {
        this.title = title;
        setUserOnCreate(user);
    }

    /**
     * Встановлює користувача системи, що створює категорію товару та час створення категорії на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює категорію. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }
}
