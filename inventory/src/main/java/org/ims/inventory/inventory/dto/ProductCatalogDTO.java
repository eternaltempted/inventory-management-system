package org.ims.inventory.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.inventory.model.Product;
import org.ims.inventory.inventory.model.ProductBatch;
import org.ims.inventory.inventory.model.ProductCategory;
import org.ims.inventory.user.model.Account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class ProductCatalogDTO {

    /**
     * ProductRequest використовується для створення товару,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами (наприклад, дані про аудит).
     * @param sku унікальний ідентифікатор товару
     * @param name назва товару
     * @param description опис товару (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param unitMeasureId унікальний ідентифікатор одиниці виміру (якщо одиниця виміру існує)
     * @param categoryId унікальний ідентифікатор категорії товару (якщо категорія існує)
     * @param unitPrice ціна за одиницю товару
     * @param abcClassification класифікація ABC для визначення попиту товару та вплив на прибуток компанії (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param isFragile чи легко пошкодити місткість або матеріал продукту
     * @param isTemperatureSensitive чутливість продукту до температур (рекомендації зберігання в діапазоні).
     * @param containsToxicSubstance наявність токсичних або небезпечних компонентів, що негативно впливають на середовище.
     * @param requiresExpiryControl потреба в відстеженні терміну придатності
     * @see Product
     */
    public record ProductRequest(
            @NotBlank @Size(max = 50) String sku,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 254) String description,
            @NotNull Short unitMeasureId,
            @NotNull Short categoryId,
            @NotNull @PositiveOrZero BigDecimal unitPrice,
            Character abcClassification,
            boolean isFragile,
            boolean containsToxicSubstance,
            boolean isTemperatureSensitive,
            boolean requiresExpiryControl) {}

    /**
     * ProductResponse використовується для повернення клієнтові необхідної інформації про товар як відповідь (HTTP Response) на відправлений ним запит до серверної частини застосунку (HTTP Request),
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param sku унікальний ідентифікатор товару
     * @param name назва товару
     * @param description опис товару (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param unitMeasureName назва одиниці виміру
     * @param categoryTitle назва категорії товару
     * @param unitPrice ціна за одиницю товару
     * @param abcClassification класифікація ABC для визначення попиту товару та вплив на прибуток компанії (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param isFragile чи легко пошкодити місткість або матеріал продукту
     * @param isTemperatureSensitive чутливість продукту до температур (рекомендації зберігання в діапазоні).
     * @param containsToxicSubstance наявність токсичних або небезпечних компонентів, що негативно впливають на середовище.
     * @param requiresExpiryControl потреба в відстеженні терміну придатності
     * @see Product
     */
    public record ProductResponse(
            Long id,
            String sku,
            String name,
            String description,
            String unitMeasureName,
            String categoryTitle,
            BigDecimal unitPrice,
            Character abcClassification,
            boolean isFragile,
            boolean containsToxicSubstance,
            boolean isTemperatureSensitive,
            boolean requiresExpiryControl,
            OffsetDateTime createdAt,
            Integer createdBy,
            OffsetDateTime updatedAt,
            Integer updatedBy
    ) {

        public static ProductResponse toResponse(Product p) {
            Account createdBy = p.getCreatedBy();
            Account updatedBy = p.getUpdatedBy();
            return new ProductResponse(
                    p.getId(),
                    p.getSku().toUpperCase(),
                    p.getName(),
                    p.getDescription(),
                    p.getUnitMeasure().getMeasureName(),
                    p.getCategory().getTitle(),
                    p.getUnitPrice(),
                    p.getAbcClassification(),
                    p.isFragile(),
                    p.containsToxicSubstance(),
                    p.isTemperatureSensitive(),
                    p.requiresExpiryControl(),
                    p.getCreatedAt(),
                    createdBy.getId(),
                    p.getUpdatedAt(),
                    updatedBy.getId()
            );
        }

    }

    /**
     * CategoryRequest використовується для створення категорії,
     * обмежуючи доступ до полів екземпляра класу категорії для заборони коригування налаштуваннями аудиту.
     * @param title назва категорії товару
     */
    public record CategoryRequest(
            @NotBlank @Size(max=60) String title
    ) {}

    /**
     * CategoryResponse використовується для отримання екземпляра категорії товару
     * та перетворення сутності <code>ProductCategory</code> на екземпляр класу,
     * що забезпечує інкапсуляцію стану та несанкційований доступ до стану екземпляра.
     * @param id
     * @param title
     * @param createdAt
     * @param createdById
     */
    public record CategoryResponse(
            Integer id,
            String title,
            OffsetDateTime createdAt,
            Integer createdById
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати категорію товару
         * як відповідь на HTTP-запити для отримання відомостей про категорію.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param c екземпляр категорії товару
         * @return сформована відповідь від сервера на HTTP-запит
         */
        public static CategoryResponse toResponse(ProductCategory c) {
            Account createdBy = c.getCreatedBy();
            return new CategoryResponse(
                    c.getId(),
                    c.getTitle().toUpperCase(),
                    c.getCreatedAt(),
                    createdBy.getId()
            );
        }
    }

    public record UnitMeasureRequest(
            @NotBlank @Size(max=10) String measureName,
            @NotBlank @Size(max=10) String measureSymbol
    ) {}

    public record UnitMeasureResponse(
            Short id,
            String measureName,
            String measureSymbol
    ) {

        public static UnitMeasureResponse toResponse(UnitMeasure m) {
            return new UnitMeasureResponse(
                    m.getId(),
                    m.getMeasureName(),
                    m.getMeasureSymbol()
            );
        }

    }

    public record BatchRequest(
            @NotNull Product product,
            LocalDate expiryDate
    ){}

    public record BatchResponse(
            Long id,
            Product product,
            LocalDate expiryDate,
            OffsetDateTime createdAt,
            Integer createdBy
    ){

        public static BatchResponse toResponse(ProductBatch b) {
            Account user = b.getCreatedBy();
            return new BatchResponse(
                    b.getId(),
                    b.getProduct(),
                    b.getExpiryDate(),
                    b.getCreatedAt(),
                    user.getId()
            );
        }

    }
}
