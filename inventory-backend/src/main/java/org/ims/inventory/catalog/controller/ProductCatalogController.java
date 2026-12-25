package org.ims.inventory.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.service.ProductCatalogService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.ims.inventory.catalog.dto.ProductCatalogDTO.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються товарних позицій, категорій та одиниць виміру
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class ProductCatalogController {

    private final ProductCatalogService productCatalogService;

    /**
     * Запит на створення товару
     * @param dto DTO екземпляр класу <code>ProductResponse.class</code>
     * @param principal користувач, що надсилає запит для додавання інформації в поля аудиту <code>createdAt</code> / <code>createdBy</code>.
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productCatalogService.createProduct(dto, principal);
    }

    /**
     * Запит на відображення списку товарів підприємства
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @GetMapping("/products")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProducts() {
        return productCatalogService.getAllProducts();
    }

    /**
     * Запит на отримання товару за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @GetMapping("/products/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse getProduct(
            @PathVariable Long id
    ) {
        return productCatalogService.getProductById(id);
    }

    /**
     * Запит на оновлення інформації про товар за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @param dto DTO екземпляр класу <code>ProductResponse.class</code> з оновленою інформацією
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductResponse
     */
    @PatchMapping("/products/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return productCatalogService.updateProduct(id, dto, principal.getAccountId());
    }

    /**
     * Запит на видалення товару за його унікальним ідентифікатором
     * @param id ідентифікатор товару
     * @see ProductResponse
     */
    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @PathVariable Long id) {
        productCatalogService.deleteProduct(id);
    }

    /**
     * Запит на створення категорії товару
     * @param dto DTO екземпляр класу <code>CategoryResponse.class</code>
     * @param principal користувач, що надсилає запит для додавання інформації в поля аудиту <code>createdAt</code> / <code>createdBy</code>.
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see CategoryResponse
     */
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
            ) {
        return productCatalogService.createCategory(
                dto.title(), principal
        );
    }

    /**
     * Запит на оновлення інформації про категорію товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії
     * @param dto DTO екземпляр класу <code>CategoryResponse.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see CategoryResponse
     */
    @PatchMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse updateCategory(
            @PathVariable Short id,
            @Valid @RequestBody CategoryRequest dto
    ) {
        return productCatalogService.updateCategory(id, dto);
    }

    /**
     * Запит на отримання списку категорій товарів
     * @param search пошуковий запит
     * @param pageable параметри пагінації (розмір, сортування тощо)
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see CategoryResponse
     */
    @GetMapping("/categories")
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<CategoryResponse> getAllCategories(
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 5,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return new PagedModel<>(productCatalogService.getCategories(search, pageable));
    }

    /**
     * Запит на отримання категорії товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії товару
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see CategoryResponse
     */
    @GetMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse getCategoryById(
           @PathVariable Short id
    ) {
        return productCatalogService.getCategoryById(id);
    }

    /**
     * Запит на видалення категорії товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії товару
     * @see CategoryResponse
     */
    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(
            @PathVariable Short id
    ) {
        productCatalogService.deleteCategory(id);
    }

    /**
     * Запит на створення одиниці виміру
     * @param dto DTO екземпляр класу <code>UnitMeasure.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see UnitMeasureResponse
     */
    @PostMapping("/measures")
    @ResponseStatus(HttpStatus.CREATED)
    public UnitMeasureResponse createUnitMeasure(
            @Valid @RequestBody UnitMeasureRequest dto
    ) {
        return productCatalogService.createUnitMeasure(dto);
    }

    /**
     * Запит на оновлення інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @param dto DTO екземпляр класу <code>UnitMeasure.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see UnitMeasureResponse
     */
    @PatchMapping("/measures/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse updateUnitMeasure(
            @PathVariable Short id,
            @Valid @RequestBody UnitMeasureRequest dto
    ) { return productCatalogService.updateUnitMeasure(id, dto); }

    /**
     * Запит на отримання інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see UnitMeasureResponse
     */
    @GetMapping("/measures/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UnitMeasureResponse getUnitMeasureById(
            @PathVariable Short id
    ) {
        return productCatalogService.getUnitMeasureById(id);
    }

    /**
     * Запит на отримання списку одиниць виміру
     * @param search пошуковий запит
     * @param pageable параметри пагінації (розмір, сортування тощо)
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see UnitMeasureResponse
     */
    @GetMapping("/measures")
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<UnitMeasureResponse> getAllUnitMeasures(
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 5,
                    sort="id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return new PagedModel<>(productCatalogService.getAllUnitMeasures(search, pageable));
    }

    /**
     * Запит на видалення інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @see UnitMeasureResponse
     */
    @DeleteMapping("/measures/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUnitMeasure(
            @PathVariable Short id
    ) {
        productCatalogService.deleteUnitMeasure(id);
    }
}
