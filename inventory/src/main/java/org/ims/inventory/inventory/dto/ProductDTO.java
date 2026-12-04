package org.ims.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.ims.inventory.inventory.domain.Product;

import java.math.BigDecimal;

/**
 * ProductDTO використовується для створення та/або оновлення інформації про товар,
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
public record ProductDTO(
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