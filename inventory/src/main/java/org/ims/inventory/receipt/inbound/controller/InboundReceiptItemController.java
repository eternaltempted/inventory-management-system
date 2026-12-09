package org.ims.inventory.receipt.inbound.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.receipt.inbound.service.InboundReceiptItemService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються
 * проведення операцій над товарними позиціями,
 * що були включені до прибуткової накладної.
 */
@RestController
@RequestMapping("/api/inbound-receipts")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class InboundReceiptItemController {

    private final InboundReceiptItemService itemService;

    /**
     * Додавання товарної позиції до прибуткової накладної.
     * @param id унікальний ідентифікатор товарної позиції
     * @param dto екземпляр товарної позиції, що додається до накладної
     * @param principal користувач, що здійснює операцію
     * @return екземпляр товарної позиції з даними, які зберігаються у базі даних
     */
    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptDTO.InboundReceiptItemResponse addItem(
            @PathVariable Long id,
            @RequestBody @Valid InboundReceiptDTO.InboundReceiptItemRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return itemService.addItem(id, dto, principal);
    }

    /**
     * Отримання усіх товарних позицій, що закріплені за конкретною
     * прибутковою накладною.
     * @param id унікальний ідентифікатор накладної
     * @return список екземплярів товарних позицій з даними, які зберігаються у базі даних
     */
    @GetMapping("/{id}/items")
    @ResponseStatus(HttpStatus.OK)
    public List<InboundReceiptDTO.InboundReceiptItemResponse> getItems(
            @PathVariable Long id
    ) {
        return itemService.getItems(id);
    }

    /**
     * Отримання конкретної товарної позиції за унікальним ідентифікатором,
     * що закріплена за прибутковою накладною.
     * @param id унікальний ідентифікатор накладної
     * @param batchId партія товарної позиції (одна партія може містити кілька товарних позицій)
     * @return екземпляр конкретної товарної позиції з даними, які зберігаються у базі даних
     */
    @GetMapping("/{id}/items/{batchId}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptDTO.InboundReceiptItemResponse getItem(
            @PathVariable Long id,
            @PathVariable Long batchId
    ) {
        return itemService.getItem(
                new InboundReceiptItem.InboundReceiptItemId(id, batchId)
        );
    }

    /**
     * Видалення товарної позиції з прибуткової накладної за унікальним ідентифікатором
     * @param id унікальний ідентифікатор
     * @param batchId партія товарної позиції
     * @param principal користувач, що здійснює операцію видалення
     */
    @DeleteMapping("/{id}/items/{batchId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @PathVariable Long id,
            @PathVariable Long batchId,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        itemService.removeItem(id, batchId, principal);
    }
}
