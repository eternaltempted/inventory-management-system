package org.ims.inventory.domain.inventory;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.domain.user.WarehouseActor;
import org.ims.inventory.util.Validator;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра категорії товару та інформації про неї
 */
@Entity
@Table(name = "product_category")
@Getter @NoArgsConstructor
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 60)
    @NotBlank
    @Column(name = "title", nullable = false, length = 60)
    private String title;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private WarehouseActor createdBy;

    /**
     * Конструктор ініціалізації екземпляра категорії продукту з вказанням назви категорії та аудиту (створення) користувача системи.
     * @param title назва категорії продукту
     * @param actor актор, що створює категорію продукту
     */
    public ProductCategory(String title, WarehouseActor actor) {
        Validator.validateString(title, "Назва категорії");
        this.title = title;

        setActorOnCreate(actor);
    }

    /**
     * Встановлює користувача системи, що створює категорію товару та час створення категорії на поточний (з урахуванням часового поясу).
     * @param actor користувач системи, що створює категорію. Використання параметра null забороняється.
     */
    private void setActorOnCreate(WarehouseActor actor) {
        this.createdBy = Objects.requireNonNull(actor);
        this.createdAt = OffsetDateTime.now();
    }
}
