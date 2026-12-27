package org.ims.inventory.stock.controller;

import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.stock.dto.InventoryDTO;
import org.ims.inventory.stock.service.StockService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються товарних позицій на підприємстві
 */
@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class StockController {

    private final StockService stockService;

    /**
     * Завантажує усі товарні позиції інвентарю підприємства.
     * @return інвентар та залишки
     */
    @GetMapping("/api/inventory")
    public PagedModel<InventoryDTO.InventoryResponse> inventory(
            @RequestParam(required = false) @Size(max=60) String search,
            @PageableDefault(sort = "batch.expiryDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return new PagedModel<>(stockService.findAll(search, pageable));
    }

    /**
     * Завантажує список партій конкретного товару.
     * @param productId унікальний ідентифікатор товару
     * @return список партій конкретного товару
     */
    @GetMapping("/api/batches")
    public List<InventoryDTO.BatchResponse> batches(
            @RequestParam Long productId
    ) {
        return stockService.findByProduct(productId);
    }

    @Deprecated
    @GetMapping("/api/inventory/all")
    public List<InventoryDTO.InventoryResponse> getInventoryList() {
        return stockService.getInventoryList();
    }

}
