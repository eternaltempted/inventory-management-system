package org.ims.inventory.stock.dto;

import org.ims.inventory.stock.domain.Inventory;
import org.ims.inventory.stock.domain.ProductBatch;
import org.ims.inventory.user.domain.Account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Централізований доступ до класів, відповідальних за передачу даних про інвентаризаційні записи підприємства
 * між клієнтом та сервером та поверненням відповідей з використанням необхідних полів екземплярів.
 */
public class InventoryDTO {

    /**
     * Призначений для повернення інвентаризаційного запису,
     * забезпечуючи захист від прямих змін об'єкта екземпляра.
     * @param batchId ідентифікатор партії товару
     * @param productId ідентифікатор товарної позиції
     * @param productSku код товару
     * @param productName назва товару
     * @param batchNumber номер партії
     * @param expiryDate термін придатності товару
     * @param qty залишки товару
     * @param unitPrice ціна за одиницю товару
     */
    public record InventoryResponse(
            Long batchId,
            Long productId,
            String productSku,
            String productName,
            String batchNumber,
            LocalDate expiryDate,
            BigDecimal qty,
            BigDecimal unitPrice
    ) {


        /**
         * Фабричний метод, що дозволяє перетворювати партію товару
         * як відповідь на HTTP-запити для отримання відомостей про партію.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param i екземпляр партії товару
         * @return сформована відповідь від сервера на HTTP-запит
         */
        public static InventoryResponse toResponse(Inventory i) {
            ProductBatch b = i.getBatch();
            return new InventoryResponse(
                    b.getId(),
                    b.getProduct().getId(),
                    b.getProduct().getSku(),
                    b.getProduct().getName(),
                    b.getBatchNumber(),
                    b.getExpiryDate(),
                    i.getQty(),
                    b.getProduct().getUnitPrice());
        }

    }

    /**
     * Призначений для повернення партії конкретної продукції,
     * забезпечуючи захист від прямих змін об'єкта екземпляра.
     * @param id ідентифікатор партії товару
     * @param productId ідентифікатор товарної позиції
     * @param productSku код товару
     * @param productName назва товару
     * @param batchNumber номер партії
     * @param expiryDate термін придатності товару
     * @param createdAt дата та час реєстрації партії
     * @param createdByEmail користувач, що зареєстрував партію
     */
    public record BatchResponse(
            Long id,
            Long productId,
            String productSku,
            String productName,
            String batchNumber,
            LocalDate expiryDate,
            OffsetDateTime createdAt,
            String createdByEmail
    ){

        /**
         * Фабричний метод, що дозволяє перетворювати партію товару
         * як відповідь на HTTP-запити для отримання відомостей про партію.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param b екземпляр партії товару
         * @return сформована відповідь від сервера на HTTP-запит
         */
        public static BatchResponse toResponse(ProductBatch b) {
            Account user = b.getCreatedBy();
            return new BatchResponse(
                    b.getId(),
                    b.getProduct().getId(),
                    b.getProduct().getSku(),
                    b.getProduct().getName(),
                    b.getBatchNumber(),
                    b.getExpiryDate(),
                    b.getCreatedAt(),
                    user.getActor().getEmailAddress()
            );
        }

    }

}
