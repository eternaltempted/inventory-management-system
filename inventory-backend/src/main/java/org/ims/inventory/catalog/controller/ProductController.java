package org.ims.inventory.catalog.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.service.ProductService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.ims.inventory.catalog.dto.ProductCatalogDTO.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Клас, що обробляє вхідні запити, які стосуються товарних позицій
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class ProductController {

    private final ProductService productService;

    /**
     * Запит на створення товару
     * @param dto DTO екземпляр класу <code>ProductResponse.class</code>
     * @param principal користувач, що надсилає запит для додавання інформації в поля аудиту <code>createdAt</code> / <code>createdBy</code>.
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productService.createProduct(dto, principal);
    }

    /**
     * Запит на відображення списку товарів підприємства
     * @param search пошуковий запит
     * @param pageable параметри пагінації (розмір, сортування тощо)
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<ProductResponse> getAllProducts(
            @RequestParam(required = false) @Size(max=60) String search,
            @PageableDefault(
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return new PagedModel<>(productService.getAllProducts(search, pageable));
    }

    /**
     * Запит на отримання товару за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse getProduct(
            @PathVariable Long id
    ) {
        return productService.getProductById(id);
    }

    /**
     * Запит на оновлення інформації про товар за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @param dto DTO екземпляр класу <code>ProductResponse.class</code> з оновленою інформацією
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return productService.updateProduct(id, dto, principal.getAccountId());
    }

    /**
     * Запит на видалення товару за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @see ProductResponse
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
