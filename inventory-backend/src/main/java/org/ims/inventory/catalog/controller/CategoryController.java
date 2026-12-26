package org.ims.inventory.catalog.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.dto.ProductCatalogDTO;
import org.ims.inventory.catalog.service.CategoryService;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються категорій
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Запит на створення категорії товару
     * @param dto DTO екземпляр класу <code>CategoryResponse.class</code>
     * @param principal користувач, що надсилає запит для додавання інформації в поля аудиту <code>createdAt</code> / <code>createdBy</code>.
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductCatalogDTO.CategoryResponse
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductCatalogDTO.CategoryResponse createCategory(
            @Valid @RequestBody ProductCatalogDTO.CategoryRequest dto,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return categoryService.createCategory(
                dto.title(), principal
        );
    }

    /**
     * Запит на оновлення інформації про категорію товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії
     * @param dto DTO екземпляр класу <code>CategoryResponse.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductCatalogDTO.CategoryResponse
     */
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductCatalogDTO.CategoryResponse updateCategory(
            @PathVariable Short id,
            @Valid @RequestBody ProductCatalogDTO.CategoryRequest dto
    ) {
        return categoryService.updateCategory(id, dto);
    }

    /**
     * Запит на отримання списку категорій товарів
     * @param search пошуковий запит
     * @param pageable параметри пагінації (розмір, сортування тощо)
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductCatalogDTO.CategoryResponse
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<ProductCatalogDTO.CategoryResponse> getCategories(
            @RequestParam(required = false) @Size(max=60) String search,
            @PageableDefault(
                    size = 5,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return new PagedModel<>(categoryService.getCategories(search, pageable));
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductCatalogDTO.CategoryResponse> getAllCategories() {
        return categoryService.getAllCategories();
    }

    /**
     * Запит на отримання категорії товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії товару
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer).
     * @see ProductCatalogDTO.CategoryResponse
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductCatalogDTO.CategoryResponse getCategoryById(
            @PathVariable Short id
    ) {
        return categoryService.getCategoryById(id);
    }

    /**
     * Запит на видалення категорії товару за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор категорії товару
     * @see ProductCatalogDTO.CategoryResponse
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(
            @PathVariable Short id
    ) {
        categoryService.deleteCategory(id);
    }
}
