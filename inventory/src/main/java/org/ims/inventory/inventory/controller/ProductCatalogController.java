package org.ims.inventory.inventory.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.inventory.service.ProductCatalogService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.http.HttpStatus;
import org.ims.inventory.inventory.dto.ProductCatalogDTO.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class ProductCatalogController {

    private final ProductCatalogService productCatalogService;

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productCatalogService.createProduct(dto, principal.getAccountId());
    }

    @GetMapping("/products")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProducts() {
        return productCatalogService.getAllProducts();
    }

    @GetMapping("/products/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse getProduct(
            @PathVariable Long id
    ) {
        return productCatalogService.getProductById(id);
    }

    @PatchMapping("/products/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return productCatalogService.updateProduct(id, dto, principal.getAccountId());
    }

    @DeleteMapping("/products/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @PathVariable Long id) {
        productCatalogService.deleteProduct(id);
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productCatalogService.createCategory(
                dto.title(), principal.getAccountId()
        );
    }

    @PatchMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse updateCategory(
            @PathVariable Short id,
            @Valid @RequestBody CategoryRequest dto
    ) {
        return productCatalogService.updateCategory(id, dto);
    }

    @GetMapping("/categories")
    @ResponseStatus(HttpStatus.OK)
    public List<CategoryResponse> getAllCategories() {
        return productCatalogService.getAlLCategories();
    }

    @GetMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse getCategoryById(
           @PathVariable Short id
    ) {
        return productCatalogService.getCategoryById(id);
    }

    @DeleteMapping("/categories/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(
            @PathVariable Short id
    ) {
        productCatalogService.deleteCategory(id);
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
    @PostMapping("/measures")
    @ResponseStatus(HttpStatus.CREATED)
    public UnitMeasureResponse createUnitMeasure(
            @Valid @RequestBody UnitMeasureRequest dto
    ) {
        return productCatalogService.createUnitMeasure(dto);
    }

    @PatchMapping("/measures/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse updateUnitMeasure(
            @PathVariable Short id,
            @Valid @RequestBody UnitMeasureRequest dto
    ) { return productCatalogService.updateUnitMeasure(id, dto); }

    @GetMapping("/measures/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse getUnitMeasureById(
            @PathVariable Short id
    ) {
        return productCatalogService.findUnitMeasureById(id);
    }

    @GetMapping("/measures")
    @ResponseStatus(HttpStatus.OK)
    public List<UnitMeasureResponse> getAllUnitMeasures() {
        return productCatalogService.getAllUnitMeasures();
    }

    @DeleteMapping("/measures/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUnitMeasure(
            @PathVariable Short id
    ) {
        productCatalogService.deleteUnitMeasure(id);
    }
}
