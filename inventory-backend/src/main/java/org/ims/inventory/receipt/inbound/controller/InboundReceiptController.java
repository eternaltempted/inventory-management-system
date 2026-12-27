package org.ims.inventory.receipt.inbound.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO.*;
import org.ims.inventory.receipt.inbound.service.InboundReceiptService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються
 * проведення операцій над прибутковими накладними.
 */
@RestController
@RequestMapping("/api/inbound-receipts")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class InboundReceiptController {

    private final InboundReceiptService receiptService;

    /**
     * Запит на створення прибуткової накладної зі статусом
     * <code>DRAFT</code>.
     * @param dto екземпляр накладної
     * @param principal користувач, що надсилає запит на створення
     * @return екземпляр накладної з даними, що зберігаються у базі даних
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptResponse createReceipt(
            @RequestBody @Valid InboundReceiptRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return receiptService.createReceipt(dto, principal);
    }

    /**
     * Отримання повного списку прибуткових накладних з пагінацією та пошуком.
     * @param search пошуковий запит
     * @param pageable параметри пагінації
     * @return список прибуткових накладних
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<InboundReceiptResponse> getReceiptList(
            @RequestParam(required = false) @Size(max = 60) String search,
            @PageableDefault(
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return new PagedModel<>(receiptService.getReceiptList(search, pageable));
    }

    /**
     * Запит на оновлення заголовка прибуткової накладної.
     * @param id унікальний ідентифікатор накладної
     * @param dto оновлений екземпляр накладної
     * @param principal користувач, що оновлює заголовок накладної
     * @return екземпляр накладної з даними, що зберігаються у базі даних
     */
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptResponse updateHeader(
            @PathVariable Long id,
            @RequestBody @Valid InboundReceiptUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateHeader(id, dto, principal);
    }

    /**
     * Отримання прибуткової накладної за унікальним ідентифікатором
     * @param id унікальний ідентифікатор накладної
     * @return екземпляр накладної з даними, що зберігаються у базі даних
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptResponse getReceipt(
            @PathVariable Long id
    ) {
        return receiptService.getReceipt(id);
    }

    /**
     * Видалення чернетки прибуткової накладної за унікальним ідентифікатором
     * @param id унікальний ідентифікатор накладної
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDraft(
            @PathVariable Long id
    ) {
        receiptService.deleteDraft(id);
    }

    /**
     * Проведення прибуткової накладної за унікальним ідентифікатором
     * @param id унікальний ідентифікатор накладної
     * @param principal користувач, що здійснює операцію проведення
     * @return екземпляр накладної з даними та оновленим статусом, що зберігаються у базі даних
     */
    @PostMapping("/{id}/post")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptDTO.InboundReceiptResponse post(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.post(id, principal);
    }

    @Deprecated
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<InboundReceiptResponse> getAll() {
        return receiptService.getAllReceipts();
    }
}
