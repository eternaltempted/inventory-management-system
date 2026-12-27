package org.ims.inventory.receipt.outbound.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.enums.DeliveryStatus;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.common.enums.Role;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.InvalidDateException;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.receipt.outbound.domain.OutboundReceipt;
import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem;
import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.*;
import org.ims.inventory.receipt.outbound.repository.OutboundReceiptItemRepository;
import org.ims.inventory.receipt.outbound.repository.OutboundReceiptRepository;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.stock.domain.Inventory;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.CounterpartyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Клас-сервіс для керування видатковими накладними підприємства.
 * Використовується REST-контролером <code>OutboundReceiptController</code> для доступу до бази даних
 * для отримання інформації з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@Validated
@RequiredArgsConstructor
public class OutboundReceiptService {

    private final AccountRepository accounts;
    private final CounterpartyRepository counterparties;
    private final OutboundReceiptRepository receipts;
    private final OutboundReceiptItemRepository receiptItems;
    private final InventoryRepository inventoryRepository;
    private final ProductBatchRepository batches;

    /**
     * Створення чернетки видаткової накладної.
     * @param dto екземпляр видаткової накладної
     * @param principal користувач, що здійснює операцію створення чернетки
     * @return екземпляр створеної чернетки видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional
    public OutboundReceiptResponse create(
            OutboundReceiptRequest dto,
            AccountPrincipal principal
    ) {
        Account user = accounts.getReferenceById(principal.getAccountId());

        Counterparty counterparty = counterparties.findById(dto.counterpartyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Контрагента не знайдено."
                ));

        String title = FieldNormalizer.toSentenceCase(dto.title());

        if (receipts.existsByTitle(title)) {
            throw new ResourceAlreadyExistsException(
                    "Накладна з такою назвою вже існує."
            );
        }

        OutboundReceipt receipt = new OutboundReceipt(
                title,
                DocumentStatus.DRAFT,
                counterparty,
                user
        );

        return OutboundReceiptResponse.toResponse(receipts.save(receipt));
    }

    /**
     * Оновлення заголовка чернетки видаткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @param dto екземпляр видаткової накладної
     * @param principal користувач, що здійснює операцію оновлення чернетки
     * @return екземпляр оновленої чернетки видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional
    public OutboundReceiptResponse updateHeader(
            Long id,
            OutboundReceiptUpdateRequest dto,
            AccountPrincipal principal
    ) {
        OutboundReceipt outboundReceipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));

        if (outboundReceipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Редагувати можна лише чернетку накладної."
            );
        }

        Account user = accounts.getReferenceById(principal.getAccountId());
        outboundReceipt.changeHeader(
                FieldNormalizer.toSentenceCase(dto.title()),
                user
        );
        return OutboundReceiptResponse.toResponse(outboundReceipt);
    }

    /**
     * Отримання видаткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @return екземпляр видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional(readOnly = true)
    public OutboundReceiptResponse getReceipt(
            Long id
    ) {
        return receipts.findById(id)
                .map(OutboundReceiptResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));
    }

    /**
     * Здійснює пошук усіх видаткових накладних підприємства з пагінацією та пошуком.
     * @param search пошуковий запит
     * @param pageable параметри пагінації
     * @return список видаткових накладних
     */
    @Transactional(readOnly = true)
    public Page<OutboundReceiptResponse> getReceiptList(
            String search,
            Pageable pageable
    ) {
        return receipts.findBySearch(search, pageable)
                .map(OutboundReceiptResponse::toResponse);
    }

    /**
     * Видалення видаткової накладної.
     * @param id унікальний ідентифікатор накладної
     */
    @Transactional
    public void deleteDraft(Long id) {
        OutboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));
        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Видаляти можна лише чернетку накладної."
            );
        }

        receiptItems.findAllByOutboundReceipt_Id(id)
                .forEach(item -> {
                    receiptItems.delete(item);
                    receiptItems.flush();

                    batches.delete(item.getBatch());
                    batches.flush();
                });

        receipts.delete(receipt);
    }

    /**
     * Проведення видаткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @param principal користувач, що здійснює операцію проведення видаткової накладної
     * @return екземпляр видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional
    public OutboundReceiptResponse post(
            Long id,
            AccountPrincipal principal
    ) {
        OutboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessRuleViolationException(
                    "Проводити можна лише чернетку накладної."
            );
        }

        List<OutboundReceiptItem> items = receiptItems.findAllByOutboundReceipt_Id(id)
                .stream()
                .sorted(Comparator.comparing(item -> item.getBatch().getId()))
                .toList();

        if (items.isEmpty()) {
            throw new BusinessRuleViolationException(
                    "Видаткова накладна не може бути проведена без товарів."
            );
        }

        BigDecimal totalPriceWithoutVat = BigDecimal.ZERO;
        BigDecimal totalPriceWithVat = BigDecimal.ZERO;

        for (OutboundReceiptItem item : items) {

            Inventory inv = inventoryRepository.findByBatch_Id(item.getBatch().getId())
                    .orElseThrow(() -> new BusinessRuleViolationException(
                            "Залишку по партії немає."
                    ));
            inv.decreaseQty(item.getQty());

            totalPriceWithoutVat = totalPriceWithoutVat.add(item.getPriceWithoutVat());
            totalPriceWithVat = totalPriceWithVat.add(item.getPriceWithVat());
        }

        Account user = accounts.getReferenceById(principal.getAccountId());
        receipt.updateTotals(totalPriceWithoutVat, totalPriceWithVat, user);
        receipt.markCompleted(user);

        return OutboundReceiptResponse.toResponse(receipt);
    }

    /**
     * Призначення кур'єра на доставку продукції за видатковою накладною.
     * @param id унікальний ідентифікатор накладної
     * @param courierId унікальний ідентифікатор кур'єра
     * @param principal користувач, що здійснює операцію призначення кур'єра
     * @return екземпляр видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional
    public OutboundReceiptResponse assign(
            Long id,
            Integer courierId,
            AccountPrincipal principal
    ) {

        OutboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));

        if (receipt.getDeliveryStatus() != DeliveryStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "Доставка видатковою накладною вже здійснена кур'єром."
            );
        }

        if (receipt.getCourier() != null) {
            throw new BusinessRuleViolationException(
                    "Доставка видатковою накладною вже призначена кур'єру."
            );
        }

        Account courier = accounts.findById(courierId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Кур'єра не знайдено."
                ));

        if (courier.getActor().getRole() != Role.COURIER) {
            throw new BusinessRuleViolationException(
                    "Призначити можна лише користувача з роллю кур'єра.");
        }

        Account user = accounts.getReferenceById(principal.getAccountId());
        receipt.assignCourier(courier, user);

        return OutboundReceiptResponse.toResponse(receipt);
    }

    /**
     * Оновлення статусу доставки продукції за видатковою накладною.
     * Оновлення відбувається лише кур'єром.
     * @param id унікальний ідентифікатор накладної
     * @param dto екземпляр видаткової накладної (атрибути, що призначені для редагування даних статусів та дат)
     * @param principal користувач, що здійснює операцію зміни статусу доставлення
     * @return екземпляр видаткової накладної з даними, що збережені у базі даних
     */
    @Transactional
    public OutboundReceiptResponse updateDeliveryStatus(
            Long id,
            OutboundReceiptDeliveryUpdateRequest dto,
            AccountPrincipal principal
    ) {
        OutboundReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Видаткову накладну не знайдено."
                ));

        if (receipt.getCurrentStatus() != DocumentStatus.COMPLETED) {
            throw new BusinessRuleViolationException(
                    "Зміна статусу доставки можливе лише після проведення накладної."
            );
        }

        if (receipt.getCourier() == null) {
            throw new BusinessRuleViolationException(
                    "Зміна статусу доставки неможлива, оскільки кур'єра не було призначено на видаткову накладну."
            );
        }

        if (!receipt.getCourier().getId().equals(principal.getAccountId())) {
            throw new BusinessRuleViolationException(
                    "Змінити статус може лише призначений кур'єр."
            );
        }

        Account user = accounts.getReferenceById(principal.getAccountId());

        switch (dto.deliveryStatus()) {
            case DELIVERED -> {

                if (receipt.getDeliveryStatus() != DeliveryStatus.PENDING) {
                    throw new BusinessRuleViolationException(
                            String.format("Видаткову накладну вже проведено та її статус вже оновлено (%s).", receipt.getDeliveryStatus())
                    );
                }

                if (dto.deliveredAt() == null) {
                    receipt.markDelivered(OffsetDateTime.now(), user);
                    return OutboundReceiptResponse.toResponse(receipt);
                }

                if (dto.deliveredAt().isAfter(OffsetDateTime.now())) {
                    throw new InvalidDateException(
                            "Дата доставки видаткової накладної не має бути пізніше за сьогодні."
                    );
                }

                receipt.markDelivered(dto.deliveredAt(), user);
            }
            case NOT_DELIVERED -> {

                if (receipt.getDeliveryStatus() != DeliveryStatus.PENDING) {
                    throw new BusinessRuleViolationException(
                            String.format("Видаткову накладну вже проведено та її статус вже оновлено (%s).",
                                    receipt.getDeliveryStatus())
                    );
                }

                if (dto.deliveredAt() != null) {
                    throw new BusinessRuleViolationException(
                            "Дата доставки не може бути вказана при неможливості здійснення доставки."
                    );
                }

                if (dto.reasonOfFailedDelivery() == null || dto.reasonOfFailedDelivery().isBlank()) {
                    throw new BusinessRuleViolationException(
                            String.format("Причина неуспішної доставки повинна бути вказана на поточному статусі (%s)",
                                    dto.deliveryStatus())
                    );
                }

                receipt.markNotDelivered(dto.reasonOfFailedDelivery(), user);
            }
            default -> throw new BusinessRuleViolationException(
                    "Недопустимий статус доставки для цієї дії.");
        }

        return OutboundReceiptResponse.toResponse(receipt);
    }

    @Deprecated
    @Transactional(readOnly = true)
    public List<OutboundReceiptResponse> getAllReceipts() {
        return receipts.findAll()
                .stream()
                .map(OutboundReceiptResponse::toResponse)
                .toList();
    }

}
