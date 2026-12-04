package org.ims.inventory.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.ims.inventory.inventory.domain.Product;
import org.ims.inventory.user.model.Account;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class ProductDTO {

    /**
     * ProductRequest використовується для створення товару,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами (наприклад, дані про аудит).
     * @param sku унікальний ідентифікатор товару
     * @param name назва товару
     * @param description опис товару (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param unitMeasureName назва одиниці виміру
     * @param unitMeasureSymbol символ одиниці виміру
     * @param unitMeasureId унікальний ідентифікатор одиниці виміру (якщо одиниця виміру існує)
     * @param categoryTitle назва категорії товару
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
            @Size(max=50) @NotBlank String sku,
            @Size(max=100) @NotBlank String name,
            @Size(max=254) String description,
            @Size(max=10) String unitMeasureName,
            @Size(max=10) String unitMeasureSymbol,
            Short unitMeasureId,
            @Size(max=60) String categoryTitle,
            Integer categoryId,
            @NotNull @PositiveOrZero BigDecimal unitPrice,
            Character abcClassification,
            boolean isFragile,
            boolean containsToxicSubstance,
            boolean isTemperatureSensitive,
            boolean requiresExpiryControl
    ) {}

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
            Integer createdById,
            String createdByEmail
    ) {

        public static ProductResponse from(Product p) {
            Account issuer = p.getCreatedBy();
            return new ProductResponse(
                    p.getId(),
                    p.getSku(),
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
                    issuer.getId(),
                    issuer.getActor().getEmailAddress()
            );
        }

    }
}
