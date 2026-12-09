package org.ims.inventory.receipt.outbound.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.*;
import org.ims.inventory.receipt.outbound.service.OutboundReceiptService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OutboundReceiptController {
    private final OutboundReceiptService receiptService;

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping("/outbound-receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public OutboundReceiptResponse createReceipt(
            @RequestBody @Valid OutboundReceiptRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.create(dto, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PatchMapping("/outbound-receipts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse updateHeader(
            @PathVariable Long id,
            @RequestBody @Valid OutboundReceiptUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateHeader(id, dto, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @GetMapping("/outbound-receipts")
    @ResponseStatus(HttpStatus.OK)
    public List<OutboundReceiptResponse> getReceiptList() {
        return receiptService.getReceiptList();
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER', 'ROLE_COURIER')")
    @GetMapping("/outbound-receipts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse getReceipt(
            @PathVariable Long id
    ) {
        return receiptService.getReceipt(id);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @DeleteMapping("/outbound-receipts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDraft(
            @PathVariable Long id
    ) {
        receiptService.deleteDraft(id);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping("/outbound-receipts/{id}/post")
    @ResponseStatus(HttpStatus.CREATED)
    public OutboundReceiptResponse post(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.post(id, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @PostMapping("/outbound-receipts/{id}/courier")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse assign(
            @PathVariable Long id,
            Integer courierId,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.assign(id, courierId, principal);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER', 'ROLE_COURIER')")
    @PostMapping("/outbound-receipts/{id}/delivery-status")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptResponse updateDeliveryStatus(
            @PathVariable Long id,
            @RequestBody @Valid OutboundReceiptDeliveryUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateDeliveryStatus(id, dto, principal);
    }

}
