package org.ims.inventory.catalog.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.dto.ProductCatalogDTO;
import org.ims.inventory.catalog.service.UnitMeasureService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються одиниць виміру
 */
@RestController
@RequestMapping("/api/measures")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class UnitMeasureController {

    private final UnitMeasureService measureService;

    /**
     * Запит на створення одиниці виміру
     * @param dto DTO екземпляр класу <code>UnitMeasure.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see ProductCatalogDTO.UnitMeasureResponse
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductCatalogDTO.UnitMeasureResponse createUnitMeasure(
            @Valid @RequestBody ProductCatalogDTO.UnitMeasureRequest dto
    ) {
        return measureService.createUnitMeasure(dto);
    }

    /**
     * Запит на оновлення інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @param dto DTO екземпляр класу <code>UnitMeasure.class</code>
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see ProductCatalogDTO.UnitMeasureResponse
     */
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductCatalogDTO.UnitMeasureResponse updateUnitMeasure(
            @PathVariable Short id,
            @Valid @RequestBody ProductCatalogDTO.UnitMeasureRequest dto
    ) { return measureService.updateUnitMeasure(id, dto); }

    /**
     * Запит на отримання інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see ProductCatalogDTO.UnitMeasureResponse
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductCatalogDTO.UnitMeasureResponse getUnitMeasureById(
            @PathVariable Short id
    ) {
        return measureService.getUnitMeasureById(id);
    }

    /**
     * Запит на отримання списку одиниць виміру
     * @param search пошуковий запит
     * @param pageable параметри пагінації (розмір, сортування тощо)
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату сервісного шару (layer).
     * @see ProductCatalogDTO.UnitMeasureResponse
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<ProductCatalogDTO.UnitMeasureResponse> getUnitMeasures(
            @RequestParam(required = false) @Size(max=60) String search,
            @PageableDefault(
                    size = 5,
                    sort="id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return new PagedModel<>(measureService.getUnitMeasures(search, pageable));
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<ProductCatalogDTO.UnitMeasureResponse> getAllUnitMeasures() {
        return measureService.getAllUnitMeasures();
    }

    /**
     * Запит на видалення інформації про одиницю виміру за її унікальним ідентифікатором
     * @param id унікальний ідентифікатор одиниці виміру
     * @see ProductCatalogDTO.UnitMeasureResponse
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUnitMeasure(
            @PathVariable Short id
    ) {
        measureService.deleteUnitMeasure(id);
    }
}
