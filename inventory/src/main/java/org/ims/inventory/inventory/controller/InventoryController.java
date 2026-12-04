package org.ims.inventory.inventory.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.inventory.service.ProductService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.ims.inventory.inventory.dto.InventoryDTO.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final ProductService productService;

    @PostMapping("/product/create")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productService.createProduct(dto, principal.getAccountId());
    }

    @GetMapping("/product/getAll")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/product/get/{sku}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public Optional<ProductResponse> getProductBySku(
            @PathVariable @Valid @RequestParam @NotBlank String sku
    ) {
        return productService.findProductBySku(sku);
    }

    @PatchMapping("/product/edit/{productId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return productService.updateProduct(productId, dto, principal.getAccountId());
    }

    @PostMapping("/category/create")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productService.createCategory(dto.title(), principal.getAccountId());
    }

    @GetMapping("/category/get/{title}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public Optional<CategoryResponse> getCategoryByTitle(
           @PathVariable @Valid String title
    ) {
        return Optional.of(productService.findCategoryByTitle(title));
    }

    @PostMapping("/measure/create")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public UnitMeasureResponse createUnitMeasure(
            @Valid @RequestBody UnitMeasureRequest dto
    ) {
        return productService.createUnitMeasure(dto);
    }
}
