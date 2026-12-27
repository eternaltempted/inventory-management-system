package org.ims.inventory.catalog.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.domain.ProductCategory;
import org.ims.inventory.catalog.dto.ProductCatalogDTO;
import org.ims.inventory.catalog.repository.CategoryRepository;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceInUseException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Validated
@EnableCaching
public class CategoryService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final AccountRepository accounts;

    /**
     * Створення категорії товару. <p>
     * Знищує попередньо створений кеш для категорій товарів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param categoryTitle назва категорії
     * @param principal користувач, що виконує операцію створення категорії
     * @return DTO створеної категорії товару з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value={"categories", "allCategories"}, allEntries = true)
    public ProductCatalogDTO.CategoryResponse createCategory(
            String categoryTitle,
            AccountPrincipal principal
    ) {
        Validator.validateString(categoryTitle, "Категорія товару");

        Account issuer = accounts.getReferenceById(principal.getAccountId());
        String normalizedTitle = FieldNormalizer.toSentenceCase(categoryTitle);

        Optional<ProductCategory> category = categories.findByTitle(normalizedTitle);

        if (category.isPresent()) {
            throw new ResourceAlreadyExistsException(
                    String.format("Категорія товару %s вже існує.", normalizedTitle)
            );
        }

        ProductCategory newCategory = new ProductCategory(normalizedTitle, issuer);
        categories.save(newCategory);

        return ProductCatalogDTO.CategoryResponse.toResponse(newCategory);
    }

    /**
     * Оновлює інформацію про категорію товару за унікальним ідентифікатором.<p>
     * Знищує попередньо створений кеш для категорій товарів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param id унікальний ідентифікатор категорії
     * @param dto оновлена інформація про категорію товару
     * @return DTO оновленої категорії товару з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value={"categories", "allCategories"}, allEntries = true)
    public ProductCatalogDTO.CategoryResponse updateCategory(
            Short id,
            ProductCatalogDTO.CategoryRequest dto
    ) {
        Validator.validateString(dto.title(), "Назва категорії");
        String normalizedTitle = FieldNormalizer.toSentenceCase(dto.title());

        ProductCategory category = categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії товару з ідентифікатором %d не існує.", id)
                ));

        if (products.existsByCategory_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо редагувати категорію, оскільки вона використовується товарами."
            );
        }

        category.setTitle(normalizedTitle);

        return ProductCatalogDTO.CategoryResponse.toResponse(category);
    }

    /**
     * Здійснює пошук категорії товару за унікальним ідентифікатором.
     * @param id унікальний ідентифікатор категорії
     * @return відповідь сервера клієнту на запит <code>HTTP</code> (екземпляр категорії)
     */
    @Transactional(readOnly = true)
    public ProductCatalogDTO.CategoryResponse getCategoryById(Short id) {
        Validator.validateNumber(id);
        return categories.findById(id)
                .map(ProductCatalogDTO.CategoryResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії з ідентифікатором %d не існує.", id)
                ));
    }

    /**
     * Здійснює пошук усіх категорій товару з пагінацією та здійсненням пошуку.<p>
     * Створює контейнер кешу для категорій товарів задля забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@Cacheable</code>,
     * зменшуючи кількість запитів до бази даних.
     * @param search пошуковий запит
     * @param pageable параметри пагінації для отримання списку
     * @return відповідь сервера клієнту на запит <code>HTTP</code> (список категорій)
     */
    @Transactional(readOnly = true)
    @Cacheable(value="categories")
    public Page<ProductCatalogDTO.CategoryResponse> getCategories(
            String search,
            Pageable pageable
    ) {
        return categories.findBySearch(search, pageable)
                .map(ProductCatalogDTO.CategoryResponse::toResponse);
    }

    /**
     * Здійснення пошуку усіх категорій товарів.
     * @return список категорій
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "allCategories")
    public List<ProductCatalogDTO.CategoryResponse> getAllCategories() {
        return categories.findAll(Sort.by(
                        Sort.Order.asc("title")
                ))
                .stream()
                .map(ProductCatalogDTO.CategoryResponse::toResponse)
                .toList();
    }

    /**
     * Видалення категорії товару, якщо вона не використовується іншими товарами.<p>
     * Знищує попередньо створений кеш для категорій товарів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param id унікальний ідентифікатор категорії
     */
    @Transactional
    @CacheEvict(value={"categories", "allCategories"}, allEntries = true)
    public void deleteCategory(Short id) {
        ProductCategory category = categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."
                ));

        if (products.existsByCategory_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо видалити категорію, оскільки вона використовується товарами."
            );
        }

        categories.delete(category);
    }
}
