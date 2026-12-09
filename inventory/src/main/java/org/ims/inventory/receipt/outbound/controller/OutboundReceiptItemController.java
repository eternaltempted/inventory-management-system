package org.ims.inventory.receipt.outbound.controller;

import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem;
import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem.*;
import org.ims.inventory.receipt.outbound.dto.OutboundReceiptDTO.*;
import org.ims.inventory.receipt.outbound.service.OutboundReceiptItemService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/outbound-receipts")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class OutboundReceiptItemController {

    private final OutboundReceiptItemService itemService;

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public OutboundReceiptItemResponse addItem(
            @PathVariable Long id,
            @RequestBody @Valid OutboundReceiptItemRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return itemService.addItem(id, dto, principal);
    }

    @GetMapping("/{id}/items")
    @ResponseStatus(HttpStatus.OK)
    public List<OutboundReceiptItemResponse> getItems(
            @PathVariable Long id
    ) {
        return itemService.getItems(id);
    }

    @GetMapping("/{id}/items/{batchId}")
    @ResponseStatus(HttpStatus.OK)
    public OutboundReceiptItemResponse getItem(
            @PathVariable Long id,
            @PathVariable Long batchId
    ) {
        return itemService.getItem(
                new OutboundReceiptItem.OutboundReceiptItemId(id, batchId)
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
