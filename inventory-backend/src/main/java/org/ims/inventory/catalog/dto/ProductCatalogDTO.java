package org.ims.inventory.catalog.dto;

import jakarta.validation.constraints.*;
import org.ims.inventory.catalog.domain.UnitMeasure;
import org.ims.inventory.catalog.domain.Product;
import org.ims.inventory.catalog.domain.ProductCategory;
import org.ims.inventory.user.domain.Account;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Централізований доступ до класів, відповідальних за передачу даних про продукцію підприємства, категорій та одиниць виміру
 * між клієнтом та сервером та поверненням відповідей з використанням необхідних полів екземплярів.
 */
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
            @NotBlank(message = "Код товару обов'язковий.")
            @Pattern(regexp = "[A-Za-z0-9-]+", message = "SKU може містити лише англійські літери, цифри (0-9) та тире.")
            @Size(max = 50, message = "SKU не може перевищувати 60 символів.")
            String sku,

            @NotBlank(message = "Назва товару обов'язкова.")
            @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9,'`. \"-]+",
                    message = "Назва товару може містити лише англійські та українські літери, цифри (0-9) та символи (апостроф, крапка та тире).")
            @Size(max = 100, message = "Назва товару не може перевищувати 100 символів.")
            String name,

            @Size(max = 254, message = "Опис товару не може перевищувати 254 символів.")
            String description,

            @NotNull(message = "Одиниця виміру не може містити неіснуюче значення.")
            Short unitMeasureId,

            @NotNull(message = "Категорія товару не може містити неіснуюче значення.")
            Short categoryId,

            @NotNull(message = "Ціна за одиницю не може містити неіснуюче значення.")
            @PositiveOrZero(message = "Ціна за одиницю не може бути нижчою за нуль.")
            BigDecimal unitPrice,

            Character abcClassification,
            boolean isFragile,
            boolean containsToxicSubstance,
            boolean isTemperatureSensitive,
            boolean requiresExpiryControl
    ) {}

    /**
     * ProductResponse використовується для повернення клієнтові необхідної інформації про товар як відповідь
     * (HTTP Response) на відправлений ним запит до серверної частини застосунку (HTTP Request),
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param id унікальний ідентифікатор товару
     * @param sku унікальний ідентифікатор товару (текстове значення)
     * @param name назва товару
     * @param description опис товару (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param unitMeasureName назва одиниці виміру
     * @param categoryId ідентифікатор категорії товару
     * @param unitMeasureId ідентифікатор одиниці виміру
     * @param categoryTitle назва категорії товару
     * @param unitPrice ціна за одиницю товару
     * @param abcClassification класифікація ABC для визначення попиту товару та вплив на прибуток компанії (не є обов'язковим полем, може бути <code>NULL</code>)
     * @param isFragile чи легко пошкодити місткість або матеріал продукту
     * @param isTemperatureSensitive чутливість продукту до температур (рекомендації зберігання в діапазоні)
     * @param containsToxicSubstance наявність токсичних або небезпечних компонентів, що негативно впливають на середовище
     * @param requiresExpiryControl потреба в відстеженні терміну придатності
     * @param createdAt дата та час створення товару
     * @param createdByEmail електронна пошта користувача, хто здійснив операцію створення товару в системі
     * @param updatedAt дата та час оновлення товару
     * @param updatedByEmail електронна пошта користувача, хто здійснив операцію редагування товару в системі
     * @see Product
     */
    public record ProductResponse(
            Long id,
            String sku,
            String name,
            String description,
            Integer categoryId,
            String unitMeasureName,
            Short unitMeasureId,
            String categoryTitle,
            BigDecimal unitPrice,
            Character abcClassification,
            boolean isFragile,
            boolean containsToxicSubstance,
            boolean isTemperatureSensitive,
            boolean requiresExpiryControl,
            OffsetDateTime createdAt,
            String createdByEmail,
            OffsetDateTime updatedAt,
            String updatedByEmail
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати екземпляр товару
         * як відповідь на HTTP-запити для отримання відомостей про товар.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param p екземпляр товару
         * @return сформована відповідь від сервера на HTTP-запит
         */
        public static ProductResponse toResponse(Product p) {
            Account createdBy = p.getCreatedBy();
            Account updatedBy = p.getUpdatedBy();
            return new ProductResponse(
                    p.getId(),
                    p.getSku().toUpperCase(),
                    p.getName(),
                    p.getDescription(),
                    p.getCategory().getId(),
                    p.getUnitMeasure().getMeasureName(),
                    p.getUnitMeasure().getId(),
                    p.getCategory().getTitle(),
                    p.getUnitPrice(),
                    p.getAbcClassification(),
                    p.isFragile(),
                    p.containsToxicSubstance(),
                    p.isTemperatureSensitive(),
                    p.requiresExpiryControl(),
                    p.getCreatedAt(),
                    createdBy.getActor().getEmailAddress(),
                    p.getUpdatedAt(),
                    updatedBy.getActor().getEmailAddress()
            );
        }

    }

    /**
     * CategoryRequest використовується для створення категорії,
     * обмежуючи доступ до полів екземпляра класу категорії для заборони коригування налаштуваннями аудиту.
     * @param title назва категорії товару
     */
    public record CategoryRequest(
            @NotBlank(message = "Назва категорії товару обов'язкова.")
            @Pattern(regexp = "[А-Яа-яІіЇїЄєҐґ ']+", message = "Назва може містити лише українські літери, пробіли та апостроф.")
            @Size(max=60, message = "Назва не може перевищувати 60 символів.")
            String title
    ) {}

    /**
     * CategoryResponse використовується для отримання екземпляра категорії товару
     * та перетворення сутності <code>ProductCategory</code> на екземпляр класу,
     * що забезпечує інкапсуляцію стану та несанкційований доступ до стану екземпляра.
     * @param id унікальний ідентифікатор категорії
     * @param title назва категорії
     * @param createdAt час та дата створення категорії для аудиту
     * @param createdByEmail електронна пошта користувача, що здійснив операцію створення категорії
     */
    public record CategoryResponse(
            Integer id,
            String title,
            OffsetDateTime createdAt,
            String createdByEmail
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
                    c.getTitle(),
                    c.getCreatedAt(),
                    createdBy.getActor().getEmailAddress()
            );
        }
    }

    /**
     * UnitMeasureRequest використовується для створення одиниці виміру,
     * обмежуючи доступ до полів екземпляра класу одиниці виміру для заборони коригування налаштуваннями аудиту.
     * @param measureName назва одиниці виміру
     * @param measureSymbol символ одиниці виміру
     */
    public record UnitMeasureRequest(
            @NotBlank(message = "Назва одиниці виміру обов'язкова.")
            @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ]+", message = "Назва може містити лише українські літери.")
            @Size(max=10, message = "Назва одиниці виміру не повинна перевищувати 10 символів.")
            String measureName,

            @NotBlank(message = "Назва символу одиниці виміру обов'язкова.")
            @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ.]+", message = "Назва може містити лише українські літери та крапку.")
            @Size(max=10, message = "Назва символу одиниці виміру не повинна перевищувати 10 символів.")
            String measureSymbol
    ) {}

    /**
     * UnitMeasureResponse використовується для повернення відповіді клієнтові
     * під час відправлення HTTP-запитів через доступні API ендпоїнти, відображаючи інформацію про одиницю виміру.
     * @param id унікальний ідентифікатор одиниці виміру
     * @param measureName назва одиниці виміру
     * @param measureSymbol символ одиниці виміру
     */
    public record UnitMeasureResponse(
            Short id,
            String measureName,
            String measureSymbol
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати одиницю виміру товару
         * як відповідь на HTTP-запити для отримання відомостей про одиницю виміру.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param m екземпляр одиниці виміру товару
         * @return сформована відповідь від сервера на HTTP-запит
         */
        public static UnitMeasureResponse toResponse(UnitMeasure m) {
            return new UnitMeasureResponse(
                    m.getId(),
                    m.getMeasureName(),
                    m.getMeasureSymbol()
            );
        }

    }
}
