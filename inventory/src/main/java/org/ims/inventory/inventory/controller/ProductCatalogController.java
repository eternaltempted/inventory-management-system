package org.ims.inventory.inventory.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.inventory.service.InventoryService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.ims.inventory.inventory.dto.InventoryDTO.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/product/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return inventoryService.createProduct(dto, principal.getAccountId());
    }

    @GetMapping("/product/getAll")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProducts() {
        return inventoryService.getAllProducts();
    }

    @GetMapping("/product/get")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse getProductBySku(
            @RequestParam("sku") @NotBlank String sku
    ) {
        return inventoryService.findProductBySku(sku);
    }

    @PatchMapping("/product/edit")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @RequestParam("id") Long productId,
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return inventoryService.updateProduct(productId, dto, principal.getAccountId());
    }

    @DeleteMapping("/product/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @RequestParam("id") Long productId) {
        inventoryService.deleteProduct(productId);
    }

    @PostMapping("/category/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return inventoryService.createCategory(
                dto.title(), principal.getAccountId()
        );
    }

    @PatchMapping("/category/edit")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse updateCategory(
            @RequestParam("id") Short id,
            @Valid @RequestBody CategoryRequest dto
    ) {
        return inventoryService.updateCategory(id, dto);
    }

    @GetMapping("/category/getAll")
    @ResponseStatus(HttpStatus.OK)
    public List<CategoryResponse> getAllCategories() {
        return inventoryService.getAlLCategories();
    }

    @GetMapping("/category/get")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse getCategoryByTitle(
           @RequestParam("title") String title
    ) {
        return inventoryService.findCategoryByTitle(title);
    }

    @DeleteMapping("/category/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(
            @RequestParam("id") Short id
    ) {
        inventoryService.deleteCategory(id);
    }

    /**
     * Запит на створення одиниці виміру
     * @param dto DTO екземпляр класу <code>UnitMeasure.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного класу.
     * <ul>
     *     <li><code>HttpStatus.OK (200)</code>, якщо результат є успішним та одиницю виміру було створено</li>
     * </ul>
     * @see UnitMeasureResponse
     */
    @PostMapping("/measure/create")
    @ResponseStatus(HttpStatus.CREATED)
    public UnitMeasureResponse createUnitMeasure(
            @Valid @RequestBody UnitMeasureRequest dto
    ) {
        return inventoryService.createUnitMeasure(dto);
    }

    @PatchMapping("/measure/edit/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse updateUnitMeasure(
            @PathVariable Short id,
            @Valid @RequestBody UnitMeasureRequest dto
    ) { return inventoryService.updateUnitMeasure(id, dto); }

    @GetMapping("/measure/get/{name}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse getUnitMeasureByName(
            @RequestParam("name") String name
    ) {
        return inventoryService.findUnitMeasureByName(name);
    }

    @GetMapping("/measure/getAll")
    @ResponseStatus(HttpStatus.OK)
    public List<UnitMeasureResponse> getAllUnitMeasures() {
        return inventoryService.getAllUnitMeasures();
    }

    @DeleteMapping("/measure/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUnitMeasure(
            @RequestParam("id") Short id
    ) {
        inventoryService.deleteUnitMeasure(id);
    }
}
