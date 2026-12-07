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

@RestController
@RequestMapping("/api/inbound-receipts")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class InboundReceiptItemController {

    private final InboundReceiptItemService itemService;

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public InboundReceiptDTO.InboundReceiptItemResponse addItem(
            @PathVariable Long id,
            @RequestBody @Valid InboundReceiptDTO.InboundReceiptItemRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return itemService.addItem(id, dto, principal);
    }

    @GetMapping("/{id}/items")
    @ResponseStatus(HttpStatus.OK)
    public List<InboundReceiptDTO.InboundReceiptItemResponse> getItems(
            @PathVariable Long id
    ) {
        return itemService.getItems(id);
    }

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
