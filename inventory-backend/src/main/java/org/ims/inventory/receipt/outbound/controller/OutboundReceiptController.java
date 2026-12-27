package org.ims.inventory.receipt.outbound.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.*;
import org.ims.inventory.receipt.outbound.service.OutboundReceiptService;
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

@RestController
@RequestMapping("/api/outbound-receipts")
@RequiredArgsConstructor
public class OutboundReceiptController {
    private final OutboundReceiptService receiptService;

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OutboundReceiptResponse createReceipt(
            @RequestBody @Valid OutboundReceiptRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.create(dto, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse updateHeader(
            @PathVariable Long id,
            @RequestBody @Valid OutboundReceiptUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateHeader(id, dto, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<OutboundReceiptResponse> getReceiptList(
            @RequestParam(required = false) @Size(max=60) String search,
            @PageableDefault(
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return new PagedModel<>(receiptService.getReceiptList(search, pageable));
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER', 'ROLE_COURIER')")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse getReceipt(
            @PathVariable Long id
    ) {
        return receiptService.getReceipt(id);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDraft(
            @PathVariable Long id
    ) {
        receiptService.deleteDraft(id);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping("/{id}/post")
    @ResponseStatus(HttpStatus.CREATED)
    public OutboundReceiptResponse post(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.post(id, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping("/{id}/courier")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse assign(
            @PathVariable Long id,
            Integer courierId,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.assign(id, courierId, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_COURIER')")
    @PostMapping("/{id}/delivery-status")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse updateDeliveryStatus(
            @PathVariable Long id,
            @RequestBody @Valid OutboundReceiptDeliveryUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateDeliveryStatus(id, dto, principal);
    }

    @Deprecated
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<OutboundReceiptResponse> getAll() {
        return receiptService.getAllReceipts();
    }
}
