package org.ims.inventory.inventory.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.inventory.dto.ProductDTO;
import org.ims.inventory.inventory.service.ProductService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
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
    public void createProduct(
            @Valid @RequestBody ProductDTO.ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        productService.createProduct(dto, principal.getAccountId());
    }

    @GetMapping("/product/getAll")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductDTO.ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/product/get")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public Optional<ProductDTO.ProductResponse> getProductBySku(
            @Valid @RequestParam @NotBlank String sku
    ) {
        return productService.getProductBySku(sku);
    }

//    @PatchMapping("/product/edit")
//    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
//    @ResponseStatus(HttpStatus.OK)
//    public Optional<ProductDTO.ProductResponse> editProduct(
//           @Valid @RequestParam @NotBlank String sku
//    ) {
//
//    }
}
