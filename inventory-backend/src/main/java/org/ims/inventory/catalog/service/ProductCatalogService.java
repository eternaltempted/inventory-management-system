package org.ims.inventory.catalog.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.repository.UnitMeasureRepository;
import org.ims.inventory.catalog.controller.ProductCatalogController;
import org.ims.inventory.common.exception.*;
import org.ims.inventory.catalog.domain.UnitMeasure;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.catalog.domain.Product;
import org.ims.inventory.catalog.domain.ProductCategory;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.catalog.dto.ProductCatalogDTO.*;
import org.ims.inventory.catalog.repository.ProductCategoryRepository;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

/**
 * Клас-сервіс для керування товарними позиціями, категоріями та одиницями виміру підприємства.
 * Використовується REST-контролером <code>ProductCatalogController</code> для доступу до бази даних для отримання інформації
 * з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 * <p>
 * Сервіс використовує <code>@Cacheable</code> та <code>@EnableCaching</code> для реалізації кешу та зменшення кількості запитів безпосередньо до БД,
 * проте при додаванні нового запису до таблиці бази даних,
 * кеш очищається і записується при наступному запиті на отримання записів через відповідні методи після збереження запису.
 * @see Product Сутність товару
 * @see ProductCategory Сутність категорії товару
 * @see UnitMeasure Сутність одиниці виміру
 * @see ProductCatalogController REST-контролер, що використовує поточний шар сервісу
 * @see ProductRepository інтерфейс взаємодії сутностей товарів з базою даних
 * @see UnitMeasureRepository інтерфейс взаємодії сутностей одиницю виміру з базою даних
 * @see ProductCategoryRepository інтерфейс взаємодії сутностей категорій товарів з базою даних

 */
@Service
@RequiredArgsConstructor
@Validated
@EnableCaching
public class ProductCatalogService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final UnitMeasureRepository measures;
    private final AccountRepository accounts;
    private final ProductBatchRepository batches;

    /**
     * Створення товару в базі даних застосунку з перевіркою категорії
     * та одиниці вимірювання на існування в записах таблиць бази даних.
     * @param dto DTO створеного товару з даними, збереженими в базі даних
     * @param principal користувач, що проводить операцію створення товару
     * @return DTO створеного товару з даними, збереженими в базі даних
     */
    @Transactional
    public ProductResponse createProduct(
            ProductRequest dto,
            AccountPrincipal principal
    ) {
        Account issuer = accounts.getReferenceById(principal.getAccountId());
        String sku = FieldNormalizer.toUpperCase(dto.sku());

        ProductCategory category = categories.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."
                ));

        UnitMeasure unitMeasure = measures.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        if (products.existsBySku(sku)) {
            throw new ResourceAlreadyExistsException(
                    String.format("Товар з ідентифікатором %s вже існує.", sku)
            );
        }

        Product product = new Product(
                FieldNormalizer.toSentenceCase(dto.name()),
                sku,
                dto.description(),
                category,
                unitMeasure,
                dto.unitPrice(),
                dto.abcClassification(),
                dto.isFragile(),
                dto.isTemperatureSensitive(),
                dto.containsToxicSubstance(),
                dto.requiresExpiryControl(),
                issuer
        );

        products.save(product);

        return ProductResponse.toResponse(product);
    }

    /**
     * Оновлення інформації про товар у підприємстві та оновлення даних
     * про аудит конкретного товару (атрибути <code>createdBy</code> / <code>updatedBy</code>)
     *
     * @param dto оновлена інформація про товар
     * @param accountId користувач, що вносить зміни до інформації
     * @return DTO оновленого товару з даними, збереженими в базі даних
     */
    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductRequest dto,
            Integer accountId
    ) {
        Account issuer = accounts.getReferenceById(accountId);

        Product product = products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Товар не знайдено."
                ));

        if (!FieldNormalizer.toUpperCase(dto.sku()).equals(product.getSku())) {
            throw new ImmutableFieldException(
                    "Ідентифікатор товару не може бути змінено."
            );
        }

        ProductCategory category = categories.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорії товару не знайдено."
                ));

        UnitMeasure measure = measures.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        product.changeProductDetails(
                FieldNormalizer.toSentenceCase(dto.name()),
                dto.sku(),
                dto.description(),
                category,
                measure,
                dto.unitPrice(),
                dto.abcClassification(),
                issuer
        );

        product.changeHandlingRequirements(
                dto.isFragile(), dto.isTemperatureSensitive(),
                dto.containsToxicSubstance(), dto.requiresExpiryControl(),
                issuer
        );

        return ProductResponse.toResponse(product);
    }

    /**
     * Отримання усіх товарів підприємства.
     * @return DTO усіх товарів з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return products.findAll().stream()
                .map(ProductResponse::toResponse)
                .toList();
    }

    /**
     * Отримання конкретного товару підприємства за його унікальним ідентифікатором.
     * @param id унікальний ідентифікатор товару
     * @return DTO конкретного товару з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Validator.validateObject(id, "Ідентифікатор товару");
        return products.findById(id)
                .map(ProductResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з ідентифікатором %d не існує.", id)
                ));
    }

    /**
     * Видалення товару з системи, якщо він не має історій надходжень за його унікальним ідентифікатором
     * @param id унікальний ідентифікатор товару
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product product = products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з ідентифікатором %s не існує.", id)
                ));

        if (batches.existsByProduct_Id(id)) {
            throw new BusinessRuleViolationException(
                    "Товар неможливо видалити, оскільки він має історію надходжень."
            );
        }

        products.delete(product);
    }

    /**
     * Створення категорії товару. <p>
     * Знищує попередньо створений кеш для категорій товарів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param categoryTitle назва категорії
     * @param principal користувач, що виконує операцію створення категорії
     * @return DTO створеної категорії товару з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value="categories", allEntries = true)
    public CategoryResponse createCategory(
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

        return CategoryResponse.toResponse(newCategory);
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
    @CacheEvict(value="categories", allEntries = true)
    public CategoryResponse updateCategory(
            Short id,
            CategoryRequest dto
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

        return CategoryResponse.toResponse(category);
    }

    /**
     * Здійснює пошук категорії товару за унікальним ідентифікатором.
     * @param id унікальний ідентифікатор категорії
     * @return відповідь сервера клієнту на запит <code>HTTP</code> (екземпляр категорії)
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Short id) {
        Validator.validateNumber(id);
        return categories.findById(id)
                .map(CategoryResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії з ідентифікатором %d не існує.", id)
                ));
    }

    /**
     * Здійснює пошук усіх категорій товару.<p>
     * Створює контейнер кешу для категорій товарів задля забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@Cacheable</code>,
     * зменшуючи кількість викликів до бази даних.
     * @param search пошуковий запит
     * @param pageable параметри пагінації для отримання списку
     * @return відповідь сервера клієнту на запит <code>HTTP</code> (список категорій)
     */
    @Transactional(readOnly = true)
    @Cacheable(value="categories")
    public Page<CategoryResponse> getCategories(
            String search,
            Pageable pageable
    ) {
        return categories.findBySearch(search, pageable)
                .map(CategoryResponse::toResponse);
    }

    /**
     * Видалення категорії товару, якщо вона не використовується іншими товарами.<p>
     * Знищує попередньо створений кеш для категорій товарів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param id унікальний ідентифікатор категорії
     */
    @Transactional
    @CacheEvict(value="categories", allEntries = true)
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

    /**
     * Створення одиниці виміру.<p>
     * Знищує попередньо створений кеш для одиниць виміру для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param dto екземпляр одиниці виміру (назва та символ)
     * @return DTO створеної одиниці виміру з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value="measures", allEntries = true)
    public UnitMeasureResponse createUnitMeasure(
            UnitMeasureRequest dto
    ) {
        Validator.validateString(dto.measureName(), "Назва одиниці виміру");
        Validator.validateString(dto.measureSymbol(), "Символ одиниці виміру");

        String normalizedName = FieldNormalizer.toSentenceCase(dto.measureName());
        String normalizedSymbol = FieldNormalizer.toLowerCase(dto.measureSymbol());

        if (measures.existsByMeasureNameOrMeasureSymbol(normalizedName, normalizedSymbol)) {
            throw new ResourceAlreadyExistsException(
                    String.format("Одиниця виміру %s (%s) вже існує.",
                            normalizedName, normalizedSymbol)
            );
        }

        UnitMeasure measure = new UnitMeasure(
                normalizedName, normalizedSymbol
        );

        measures.save(measure);
        return UnitMeasureResponse.toResponse(measure);
    }

    /**
     * Оновлення інформації про одиницю виміру, якщо вона не використовується товарами.<p>
     * Знищує попередньо створений кеш для одиниць виміру для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>.
     * @param id унікальний ідентифікатор одиниці виміру
     * @param dto оновлений екземпляр одиниці виміру (назва та символ)
     * @return DTO оновленої одиниці виміру з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value="measures", allEntries = true)
    public UnitMeasureResponse updateUnitMeasure(
            Short id,
            UnitMeasureRequest dto
    ) {
        Validator.validateString(dto.measureName(), "Назва одиниці виміру");
        Validator.validateString(dto.measureSymbol(), "Символ одиниці виміру");

        String normalizedName = FieldNormalizer.toSentenceCase(dto.measureName());
        String normalizedSymbol = FieldNormalizer.toLowerCase(dto.measureSymbol());

        UnitMeasure unitMeasure = measures.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру %s (%s) не існує.",
                                normalizedName, normalizedSymbol)
                ));

        if (products.existsByUnitMeasure_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо редагувати одиницю виміру, оскільки вона використовується товарами."
            );
        }

        unitMeasure.updateUnitMeasure(normalizedName, normalizedSymbol);

        return UnitMeasureResponse.toResponse(unitMeasure);
    }


    /**
     * Здійснює пошук усіх одиниць виміру в системі.
     * Створює контейнер кешу для одиниць виміру товарів задля забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@Cacheable</code>,
     * зменшуючи кількість викликів до бази даних.
     * @param search пошуковий запит
     * @param pageable параметри пагінації для отримання списку
     * @return DTO одиниць виміру з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "measures")
    public Page<UnitMeasureResponse> getAllUnitMeasures(String search, Pageable pageable) {
        return measures.findBySearch(search, pageable)
                .map(UnitMeasureResponse::toResponse);
    }

    /**
     * Здійснює пошук одиниці виміру за унікальним ідентифікатором.
     * @param id унікальний ідентифікатор одиниці виміру
     * @return DTO конкретної одиниці виміру з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    public UnitMeasureResponse getUnitMeasureById(Short id) {
        Validator.validateNumber(id);
        return measures.findById(id)
                .map(UnitMeasureResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру за ідентифікатором %d не існує.", id)
                ));
    }

    /**
     * Видалення інформації про одиницю виміру, якщо вона не використовується товарами.<p>
     * Знищує попередньо створений кеш для одиниць виміру для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>ґ
     * @param id унікальний ідентифікатор одиниці виміру
     */
    @Transactional
    @CacheEvict(value="measures", allEntries = true)
    public void deleteUnitMeasure(Short id) {
        Validator.validateNumber(id);
        UnitMeasure measure = measures.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю виміру не знайдено."
                ));

        if (products.existsByUnitMeasure_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо видалити одиницю виміру, оскільки вона використовується товарами."
            );
        }

        measures.delete(measure);
    }
}
