package org.ims.inventory.receipt.outbound.dto;

import jakarta.validation.constraints.*;
import org.ims.inventory.common.enums.DeliveryStatus;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.receipt.outbound.domain.OutboundReceipt;
import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem;
import org.ims.inventory.user.domain.Actor;
import org.ims.inventory.user.domain.Counterparty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Централізований доступ до класів, відповідальних за передачу даних про реєстрацію видаткових накладних
 * між клієнтом та сервером та поверненням відповідей з використанням необхідних полів екземплярів.
 */
public class OutboundReceiptDTO {

    /**
     * Запит на формування видаткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра видаткової накладної.
     * @param title заголовок видаткової накладної
     * @param counterpartyId ідентифікатор контрагента
     */
    public record OutboundReceiptRequest(
            @NotBlank(message = "Назва видаткової накладної обов'язкова.")
            @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№' -]+",
                    message = "Назва видаткової накладної може містити лише англійські та українські літери, цифри, символи (№, #,', -) та пробіли")
            String title,
            Integer counterpartyId
            ) {}

    /**
     * Запит на оновлення шапки видаткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра видаткової накладної.
     * @param title назва прибуткової накладної
     * @param counterpartyId ідентифікатор контрагента
     */
    public record OutboundReceiptUpdateRequest(
            @NotBlank(message = "Назва видаткової накладної обов'язкова.")
            @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№' -]+",
                    message = "Назва видаткової накладної може містити лише англійські та українські літери, цифри, символи (№, #,', -) та пробіли")
            String title,

            @NotNull(message = "Ідентифікатор контрагента не має бути порожнім.")
            Integer counterpartyId
            ) {}

    /**
     * Запит на оновлення статусу доставки продукції за видатковою накладною
     * з інкапсуляцією внутрішніх полів екземпляра видаткової накладної.
     * @param deliveredAt дата та час доставки продукції за видатковою накладною
     * @param deliveryStatus статус доставки
     */
    public record OutboundReceiptDeliveryUpdateRequest(
            @PastOrPresent(message = "Дата доставки не має бути в майбутньому.")
            OffsetDateTime deliveredAt,

            @NotNull(message="Статус доставки не має бути порожнім значенням.")
            DeliveryStatus deliveryStatus,

            String reasonOfFailedDelivery
    ) {}

    /**
     * Повернення клієнтові необхідної інформації про видаткову накладну
     * як відповідь на відправлений ним запит до серверної частини застосунку,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param id ідентифікатор накладної
     * @param title назва видаткової накладної
     * @param currentStatus поточний статус документа
     * @param createdAt дата та час створення видаткової накладної
     * @param createdByEmail електронна пошта користувача, що створив накладну
     * @param updatedAt дата та час оновлення видаткової накладної
     * @param updatedByEmail електронна пошта користувача, що здійснив оновлення накладної
     * @param counterpartyEmail електронна пошта контрагента
     * @param counterpartyId унікальний ідентифікатор контрагента
     * @param courierEmail електронна пошта кур'єра
     * @param deliveredAt дата та час доставлення продукції
     * @param deliveryStatus статус доставки
     * @param reasonOfFailedDelivery причина неможливості доставити продукції
     * @param totalSumWithoutVat загальна вартість продукції за видатковою накладною без урахування ПДВ
     * @param totalSumWithVat загальна вартість продукції за видатковою накладною з урахуванням ПДВ
     */
    public record OutboundReceiptResponse(
            Long id,
            String title,
            DocumentStatus currentStatus,
            OffsetDateTime createdAt,
            String createdByEmail,
            OffsetDateTime updatedAt,
            String updatedByEmail,
            String counterpartyEmail,
            Integer counterpartyId,
            String courierEmail,
            OffsetDateTime deliveredAt,
            DeliveryStatus deliveryStatus,
            String reasonOfFailedDelivery,
            BigDecimal totalSumWithoutVat,
            BigDecimal totalSumWithVat
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати видаткову накладну
         * як відповідь на HTTP-запити для отримання відомостей про неї.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param note екземпляр видаткової накладної
         * @return екземпляр видаткової накладної з даними, що зберігаються в базі даних
         */
        public static OutboundReceiptResponse toResponse(OutboundReceipt note) {

            Actor createdBy = note.getCreatedBy().getActor();
            Actor updatedBy = note.getUpdatedBy().getActor();
            Counterparty counterparty = note.getCounterparty();

            return new OutboundReceiptResponse(
                    note.getId(),
                    note.getTitle(),
                    note.getCurrentStatus(),
                    note.getCreatedAt(),
                    createdBy.getEmailAddress(),
                    note.getUpdatedAt(),
                    updatedBy.getEmailAddress(),
                    counterparty.getEmailAddress(),
                    counterparty.getId(),
                    note.getCourier() == null
                            ? null : note.getCourier().getActor().getEmailAddress(),
                    note.getDeliveredAt(),
                    note.getDeliveryStatus(),
                    note.getReasonOfFailedDelivery(),
                    note.getTotalSumWithoutVat(),
                    note.getTotalSumWithVat()
            );
        }

    }

    /**
     * Запит на формування товарної позиції видаткової накладної
     * з інкапсуляцією внутрішніх полів екземпляра сутності позиції видаткової накладної.
     * @param outboundDeliveryId ідентифікатор накладної
     * @param batchId номер партії
     * @param qty кількість товару для доставки
     * @param vatPercentage відсоток ПДВ
     */
    public record OutboundReceiptItemRequest(
            @NotNull(message = "Значення ідентифікатора видаткової накладної не може бути порожнім.")
            Long outboundDeliveryId,

            @NotNull (message = "Значення ідентифікатора партії не може бути порожнім.")
            Long batchId,

            @NotNull (message = "Значення кількості товару за видатковою накладною не може бути порожнім.")
            @PositiveOrZero (message = "Кількість товару не має бути нижчою за нуль.")
            BigDecimal qty,

            @NotNull (message = "Значення відсотка ПДВ за видатковою накладною не може бути порожньою.")
            @PositiveOrZero (message = "Відсоток ПДВ не має бути нижчим за нуль.")
            BigDecimal vatPercentage
            ) {
    }

    /**
     * Повернення клієнтові необхідної інформації про товарну позицію видаткової накладної
     * як відповідь на відправлений ним запит до серверної частини застосунку,
     * обмежуючи доступ до полів, що змінюються бізнес-правилами.
     * @param outboundDeliveryId ідентифікатор накладної
     * @param batchId номер партії
     * @param batchNumber код партії
     * @param qty кількість товару для доставки
     * @param unitPrice ціна за одиницю товару
     * @param priceWithoutVat ціна без урахування ПДВ
     * @param priceWithVat ціна з урахуванням ПДВ
     * @param vatPercentage відсоток ПДВ
     */
    public record OutboundReceiptItemResponse(
            Long outboundDeliveryId,
            Long batchId,
            String batchNumber,
            BigDecimal qty,
            BigDecimal unitPrice,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            BigDecimal vatPercentage
    ) {

        /**
         * Фабричний метод, що дозволяє перетворювати товарну позицію видаткової накладної
         * як відповідь на HTTP-запити для отримання відомостей про неї.
         * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
         * @param item екземпляр видаткової накладної
         * @param rate відсоток ПДВ
         * @return екземпляр товарної позиції видаткової накладної з даними, що зберігаються в базі даних
         */
        public static OutboundReceiptItemResponse toResponse(OutboundReceiptItem item,
                                                             BigDecimal rate) {
            return new OutboundReceiptItemResponse(
                    item.getOutboundReceipt().getId(),
                    item.getBatch().getId(),
                    item.getBatch().getBatchNumber(),
                    item.getQty(),
                    item.getUnitPrice(),
                    item.getPriceWithoutVat(),
                    item.getPriceWithVat(),
                    rate
            );
        }
    }
}