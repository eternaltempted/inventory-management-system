package org.ims.inventory.receipt.inbound.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO;
import org.ims.inventory.receipt.inbound.dto.InboundReceiptDTO.*;
import org.ims.inventory.receipt.inbound.service.InboundReceiptService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class InboundReceiptController {

    private final InboundReceiptService receiptService;

    @PostMapping("/inbound-receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptResponse createReceipt(
            @RequestBody @Valid InboundReceiptRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return receiptService.createReceipt(dto, principal);
    }

    @PatchMapping("/inbound-receipts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptResponse updateHeader(
            @PathVariable Long id,
            @RequestBody @Valid InboundReceiptUpdateRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.updateHeader(id, dto, principal);
    }

    @GetMapping("/inbound-receipts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptResponse getReceipt(
            @PathVariable Long id
    ) {
        return receiptService.getReceipt(id);
    }

    @DeleteMapping("/inbound-receipts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDraft(
            @PathVariable Long id
    ) {
        receiptService.deleteDraft(id);
    }

    @PostMapping("/{id}/post")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptDTO.InboundReceiptResponse post(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.post(id, principal);
    }
}
