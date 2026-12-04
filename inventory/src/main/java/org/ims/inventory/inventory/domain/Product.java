package org.ims.inventory.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.common.util.Validator;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра товару з зазначенням параметрів про умови зберігання, класифікацію та опис.
 */
@Entity
@Table(name = "product")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 50)
    @NotBlank
    @Column(name = "sku", updatable = false, unique = true, nullable = false, length = 50)
    private String sku;

    @Size(max = 100)
    @NotBlank
    @Column(name = "name", length = 100)
    private String name;

    @Size(max = 254)
    @Column(name = "description", length = 254)
    private String description;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private Account createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", nullable = false)
    private Account updatedBy;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_measure", nullable = false)
    private UnitMeasure unitMeasure;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @NotNull @PositiveOrZero
    @Column(name = "unit_price", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "abc_classification", length = 1)
    private Character abcClassification;

    @Column(name = "is_fragile", nullable = false)
    private boolean isFragile = false;

    @Column(name = "contains_toxic_substance", nullable = false)
    @Getter(AccessLevel.NONE)
    private boolean containsToxicSubstance = false;

    @Column(name = "is_temperature_sensitive", nullable = false)
    private boolean isTemperatureSensitive = false;

    @Column(name = "requires_expiry_control", nullable = false)
    @Getter(AccessLevel.NONE)
    private boolean requiresExpiryControl = false;

    /**
     * Конструктор ініціалізації товару в системі
     * Використання значення null забороняється при реєстрації товару, окрім параметра <code>description</code> та <code>abcClassification</code>
     * @param name назва товару, що реєструється в системі (Coca-Cola)
     * @param sku ідентифікатор товару, що реєструється в системі (SKU-001)
     * @param description опис товару, що реєструється в системі
     * @param category категорія товару, що реєструється в системі (Drinks)
     * @param measure одиниця вимірювання товару (мл., л., шт.)
     * @param unitPrice ціна одиниці товару (грн)
     * @param abcClassification класифікація ABC для позначення попиту товару
     * @param isFragile чи легко пошкодити місткість або матеріал продукту
     * @param isTemperatureSensitive чутливість продукту до температур (рекомендації зберігання в діапазоні)
     * @param containsToxicSubstance наявність токсичних або небезпечних компонентів, що негативно впливають на середовище
     * @param requiresExpiryControl потреба в відстеженні терміну придатності
     * @param issuer користувач, що здійснює створення товару
     */
    public Product(
            String name,
            String sku,
            String description,
            ProductCategory category,
            UnitMeasure measure,
            BigDecimal unitPrice,
            Character abcClassification,
            boolean isFragile,
            boolean isTemperatureSensitive,
            boolean containsToxicSubstance,
            boolean requiresExpiryControl,
            Account issuer
    ) {
        this.name = name;
        this.sku = sku;
        this.description = description;
        this.category = category;
        this.unitMeasure = measure;
        this.unitPrice = unitPrice;
        this.abcClassification = abcClassification;
        this.isFragile = isFragile;
        this.isTemperatureSensitive = isTemperatureSensitive;
        this.containsToxicSubstance = containsToxicSubstance;
        this.requiresExpiryControl = requiresExpiryControl;

        setUserOnCreate(issuer);
        setUserOnUpdate(issuer);
    }

    /**
     * Реєструє товар, дозволяючи заповнити обов'язкові поля:
     * <ul>
     *     <li>Назва товару</li>
     *     <li>Ідентифікатор товару</li>
     *     <li>Опис</li>
     *     <li>Категорія</li>
     *     <li>Одиниця вимірювання</li>
     *     <li>Ціна одиниці</li>
     * </ul>
     * Використання значення null забороняється при реєстрації товару, окрім параметра <code>description</code>
     * @param name назва товару, що реєструється в системі (Coca-Cola)
     * @param sku ідентифікатор товару, що реєструється в системі (SKU-001)
     * @param description опис товару, що реєструється в системі
     * @param category категорія товару, що реєструється в системі (Drinks)
     * @param measure одиниця вимірювання товару (мл., л., шт.)
     * @param unitPrice ціна одиниці товару (грн)
     * @param abcClassification класифікація ABC для позначення попиту товару
     * @param issuer користувач, що реєструє товар
     */
    public void changeProductDetails(
            String name,
            String sku,
            String description,
            ProductCategory category,
            UnitMeasure measure,
            BigDecimal unitPrice,
            Character abcClassification,
            Account issuer
            ) {
        this.name = name;
        this.sku = sku;
        this.description = description;
        this.category = category;
        this.unitMeasure = measure;
        this.abcClassification = abcClassification;
        this.unitPrice = unitPrice;
        setUserOnUpdate(issuer);
    }

    /**
     * Встановлює рекомендації щодо зберігання та переміщення продукту на підприємстві
     * @param isFragile чи легко пошкодити місткість або матеріал продукту
     * @param isTemperatureSensitive чутливість продукту до температур (рекомендації зберігання в діапазоні).
     * @param containsToxicSubstance наявність токсичних або небезпечних компонентів, що негативно впливають на середовище.
     * @param requiresExpiryControl потреба в відстеженні терміну придатності
     * @param issuer користувач, що встановлює значення
     */
    public void changeHandlingRequirements(
            boolean isFragile,
            boolean isTemperatureSensitive,
            boolean containsToxicSubstance,
            boolean requiresExpiryControl,
            Account issuer
    ) {
        this.isFragile = isFragile;
        this.isTemperatureSensitive = isTemperatureSensitive;
        this.containsToxicSubstance = containsToxicSubstance;
        this.requiresExpiryControl = requiresExpiryControl;
        setUserOnUpdate(issuer);
    }

    /**
     * Встановлює користувача системи, що створює товар та час створення товару на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює товар. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }

    /**
     * Встановлює користувача системи, що оновлює параметри товару та час зміни товару на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що оновлює параметри товару. Використання параметра null забороняється.
     */
    private void setUserOnUpdate(Account user) {
        this.updatedBy = Objects.requireNonNull(user);
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Повертає наявність небезпечних (отруйних) речовин або хімікатів.
     * @return <code>true</code>, якщо містить, <code>false</code> - не містить.
     */
    public boolean containsToxicSubstance() {
        return containsToxicSubstance;
    }

    /**
     * Повертає необхідність слідкувати за терміном придатності товару
     * @return <code>true</code>, якщо необхідно, інакше - <code>false</code>.
     */
    public boolean requiresExpiryControl() {
        return requiresExpiryControl;
    }
}
