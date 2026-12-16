package org.ims.inventory.receipt.inbound.dto;

import jakarta.validation.constraints.*;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.user.domain.Counterparty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Централізований доступ до класів, відповідальних за передачу даних про реєстрацію прибуткових накладних
 * між клієнтом та сервером та поверненням відповідей з використанням необхідних полів екземплярів.
 */
public class InboundReceiptDTO {

    /**
     * Запит на формування прибуткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра прибуткової накладної.
     * @param title заголовок прибуткової накладної
     * @param counterpartyId ідентифікатор контрагента
     * @param deliveredAt дата ча час доставлення позицій
     */
    public record InboundReceiptRequest(
            @NotBlank(message = "Назва прибуткової накладної обов'язкова.")
            @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№ '-]+",
                    message = "Назва видаткової накладної може містити лише англійські та українські літери, цифри, символи (№, #,', -) та пробіли")
            @Size(max=100, message = "Назва прибуткової накладної не може перевищувати 100 символів.")
            String title,
            Integer counterpartyId,
            
            @PastOrPresent(message = "Дата доставки продукції за прибутковою накладною не може бути в майбутньому.")
            OffsetDateTime deliveredAt
    ) {}

    /**
     * Запит на оновлення прибуткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра прибуткової накладної.
     * @param title назва прибуткової накладної
     * @param counterpartyId ідентифікатор контрагента
     * @param deliveredAt дата доставки продукції за прибутковою накладною
     */
    public record InboundReceiptUpdateRequest(
            @NotBlank(message = "Назва прибуткової накладної обов'язкова.")
            @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№ '-]+",
                    message = "Назва видаткової накладної може містити лише англійські та українські літери, цифри, символи (№, #,', -) та пробіли")
            @Size(max=100, message = "Назва прибуткової накладної не може перевищувати 100 символів.")
            String title,

            @NotNull(message = "Ідентифікатор контрагента не може бути порожнім.")
            Integer counterpartyId,

            @PastOrPresent(message = "Дата доставки продукції за прибутковою накладною не може бути в майбутньому.")
            OffsetDateTime deliveredAt
    ) {}

    /**
     * Повернення клієнтові необхідної інформації про прибуткову накладну
     * як відповідь на відправлений ним запит до серверної частини застосунку,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param id ідентифікатор накладної
     * @param title назва видаткової накладної
     * @param currentStatus поточний статус документа
     * @param createdAt дата та час створення прибуткової накладної
     * @param createdByEmail електронна пошта користувача, що створив накладну
     * @param updatedAt дата та час оновлення прибуткової накладної
     * @param updatedByEmail електронна пошта користувача, що здійснив оновлення накладної
     * @param counterpartyEmail електронна пошта контрагента
     * @param counterpartyId унікальний ідентифікатор контрагента
     * @param deliveredAt дата та час доставлення продукції
     * @param totalSumWithoutVat загальна вартість продукції за прибутковою накладною без урахування ПДВ
     * @param totalSumWithVat загальна вартість продукції за прибутковою накладною з урахуванням ПДВ
     */
    public record InboundReceiptResponse(
            Long id,
            String title,
            DocumentStatus currentStatus,
            OffsetDateTime createdAt,
            String createdByEmail,
            OffsetDateTime updatedAt,
            String updatedByEmail,
            String counterpartyEmail,
            Integer counterpartyId,
            OffsetDateTime deliveredAt,
            BigDecimal totalSumWithoutVat,
            BigDecimal totalSumWithVat
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати прибуткову накладну
         * як відповідь на HTTP-запити для отримання відомостей про неї.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param receipt екземпляр прибуткової накладної
         * @return екземпляр прибуткової накладної з даними, що зберігаються в базі даних
         */
        public static InboundReceiptResponse toResponse(InboundReceipt receipt) {

            String userOnCreateEmail = receipt.getCreatedBy().getActor().getEmailAddress();
            String userOnUpdateEmail = receipt.getUpdatedBy().getActor().getEmailAddress();
            Counterparty counterparty = receipt.getCounterparty();

            return new InboundReceiptResponse(
                    receipt.getId(),
                    receipt.getTitle(),
                    receipt.getCurrentStatus(),
                    receipt.getCreatedAt(),
                    userOnCreateEmail,
                    receipt.getUpdatedAt(),
                    userOnUpdateEmail,
                    counterparty.getEmailAddress(),
                    counterparty.getId(),
                    receipt.getDeliveredAt(),
                    receipt.getTotalSumWithoutVat(),
                    receipt.getTotalSumWithVat()
            );
        }

    }

    /**
     * Запит на формування товарної позиції прибуткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра сутності позиції прибуткової накладної.
     * @param productId ідентифікатор товару
     * @param batchNumber номер партії
     * @param expiryDate термін придатності товару
     * @param qtyAccepted кількість фактично прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @param reasonOfDeviation причина відхилення товару
     * @param vatPercentage відсоток ПДВ
     */
    public record InboundReceiptItemRequest(
            @NotNull(message = "Ідентифікатор товару не може бути порожнім значенням.")
            Long productId,

            @NotBlank(message = "Номер партії обов'язковий.")
            @Size(max=50, message = "Причина відхилення не може перевищувати 100 символів.")
            String batchNumber,

            @FutureOrPresent(message = "Термін придатності не може бути в минулому.")
            LocalDate expiryDate,

            @NotNull(message = "Кількість прийнятого товару не може бути порожнім значенням.")
            @PositiveOrZero(message = "Кількість прийнятого товару не має бути нижчою за нуль.")
            BigDecimal qtyAccepted,

            @NotNull(message = "Кількість доставленого товару не може бути порожнім значенням.")
            @PositiveOrZero(message = "Кількість доставленого товару не має бути нижчою за нуль.")
            BigDecimal qtyDelivered,

            @Size(max=100, message = "Причина відхилення не може перевищувати 100 символів.")
            String reasonOfDeviation,

            @NotNull(message = "Відсоток ПДВ не може бути порожнім значенням.")
            @PositiveOrZero(message = "Відсоток ПДВ не має бути нижчим за нуль.")
            BigDecimal vatPercentage
            ) {}

    /**
     * Повернення клієнтові необхідної інформації про товарну позицію прибуткової накладної
     * як відповідь на відправлений ним запит до серверної частини застосунку,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param inboundReceiptId ідентифікатор прибуткової накладної
     * @param batchId ідентифікатор партії товару
     * @param batchNumber код партії товару
     * @param unitPrice ціна за одиницю товару
     * @param priceWithoutVat ціна без урахування ПДВ
     * @param priceWithVat ціна з урахуванням ПДВ
     * @param qtyAccepted кількість прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @param qtyDeviation відхилення між кількістю прийнятого товару та кількістю доставленого товару
     * @param vatPercentage відсоток ПДВ
     */
    public record InboundReceiptItemResponse(
            Long inboundReceiptId,
            Long batchId,
            String batchNumber,
            BigDecimal unitPrice,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            BigDecimal qtyAccepted,
            BigDecimal qtyDelivered,
            BigDecimal qtyDeviation,
            BigDecimal vatPercentage
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати товарну позицію прибуткової накладної
         * як відповідь на HTTP-запити для отримання відомостей про неї.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param item екземпляр товарної позиції прибуткової накладної
         * @param vatPercentage відсоток ПДВ
         * @return екземпляр товарної позиції прибуткової накладної з даними, що зберігаються в базі даних
         */
        public static InboundReceiptItemResponse toResponse(InboundReceiptItem item,
                                                            BigDecimal vatPercentage) {
            return new InboundReceiptItemResponse(
                    item.getInboundReceipt().getId(),
                    item.getBatch().getId(),
                    item.getBatch().getBatchNumber(),
                    item.getUnitPrice(),
                    item.getPriceWithoutVat(),
                    item.getPriceWithVat(),
                    item.getQtyAccepted(),
                    item.getQtyDelivered(),
                    item.getQtyDeviation(),
                    vatPercentage
            );
        }

    }
}
