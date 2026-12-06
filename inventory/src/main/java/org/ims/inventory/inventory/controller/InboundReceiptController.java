package org.ims.inventory.inventory.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.inventory.dto.InboundReceiptDTO.*;
import org.ims.inventory.inventory.model.document.InboundReceiptItem;
import org.ims.inventory.inventory.service.InboundReceiptService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/inbound-receipts/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptItemResponse addItem(
            @PathVariable Long id,
            @RequestBody @Valid InboundReceiptItemRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.addItem(id, dto, principal);
    }

    @GetMapping("/inbound-receipts/{id}/items")
    @ResponseStatus(HttpStatus.OK)
    public List<InboundReceiptItemResponse> getItems(
            @PathVariable Long id
    ) {
        return receiptService.getItems(id);
    }

    @GetMapping("/inbound-receipts/{id}/items/{batchId}")
    @ResponseStatus(HttpStatus.OK)
    public InboundReceiptItemResponse getItem(
            @PathVariable Long id,
            @PathVariable Long batchId
            ) {
        return receiptService.getItem(
                new InboundReceiptItem.InboundReceiptItemId(id, batchId)
        );
    }

    @DeleteMapping("/inbound-receipts/{id}/items/{batchId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @PathVariable Long id,
            @PathVariable Long batchId,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
       receiptService.removeItem(id, batchId, principal);
    }

    @PostMapping("/inbound-receipts/{id}/post")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptResponse post(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return receiptService.post(id, principal);
    }
}
