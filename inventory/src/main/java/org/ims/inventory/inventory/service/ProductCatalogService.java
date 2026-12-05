package org.ims.inventory.inventory.service;

import lombok.AllArgsConstructor;
import org.ims.inventory.common.exception.*;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.inventory.model.Product;
import org.ims.inventory.inventory.model.ProductCategory;
import org.ims.inventory.inventory.repository.ProductBatchRepository;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.inventory.dto.ProductCatalogDTO.*;
import org.ims.inventory.inventory.repository.ProductCategoryRepository;
import org.ims.inventory.inventory.repository.ProductRepository;
import org.ims.inventory.inventory.repository.UnitMeasureRepository;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Validated
@Service
@AllArgsConstructor
public class ProductCatalogService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final UnitMeasureRepository measureRepository;
    private final AccountRepository accountRepository;
    private final ProductBatchRepository batchRepository;

    /**
     * Створення товару в базі даних застосунку з перевіркою категорії та одиниці вимірювання на існування в записах таблиць бази даних.
     * У разі, якщо одиниця вимірювання або категорія товару не існує в системі, запис для них створюється автоматично.
     *
     * @param dto товар, що реєструється в системі (DTO-модель)
     */
    @Transactional
    public ProductResponse createProduct(
            ProductRequest dto,
            Integer accountId
    ) {
        Account issuer = accountRepository.getReferenceById(accountId);
        String sku = dto.sku().trim().toUpperCase();

        ProductCategory category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."
                ));

        UnitMeasure unitMeasure = measureRepository.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        if (productRepository.existsBySku(sku)) {
            throw new ResourceAlreadyExistsException(
                    String.format("Товар з ідентифікатором %s вже існує.", sku)
            );
        }

        Product product = new Product(
                dto.name(),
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

        productRepository.save(product);

        return ProductResponse.toResponse(product);
    }

    /**
     * Оновлення інформації про товар у підприємстві.
     *
     * @param dto оновлена інформація про товар
     * @param accountId користувач, що вносить зміни до інформації
     * @return відповідь сервера клієнту на запит <code>HTTP</code>
     */
    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductRequest dto,
            Integer accountId
    ) {
        Account issuer = accountRepository.getReferenceById(accountId);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Товар не знайдено."
                ));

        if (!dto.sku().trim().toUpperCase().equals(product.getSku())) {
            throw new ImmutableFieldException(
                    "Ідентифікатор товару не може бути змінено."
            );
        }

        ProductCategory category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорії товару не знайдено."
                ));

        UnitMeasure measure = measureRepository.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        product.changeProductDetails(
                dto.name(), dto.sku(), dto.description(),
                category, measure, dto.unitPrice(), dto.abcClassification(),
                issuer
        );

        product.changeHandlingRequirements(
                dto.isFragile(), dto.isTemperatureSensitive(),
                dto.containsToxicSubstance(), dto.requiresExpiryControl(),
                issuer
        );

        return ProductResponse.toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Validator.validateObject(id, "Ідентифікатор товару");
        return productRepository.findById(id)
                .map(ProductResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з ідентифікатором %d не існує.", id)
                ));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з ідентифікатором %s не існує.", id)
                ));

        productRepository.delete(product);
    }

    @Transactional
    public CategoryResponse createCategory(
            String categoryTitle,
            Integer accountId
    ) {
        Validator.validateString(categoryTitle, "Категорія товару");

        Account issuer = accountRepository.getReferenceById(accountId);
        String normalizedTitle = categoryTitle.trim().toUpperCase();

        Optional<ProductCategory> category = categoryRepository.findByTitle(normalizedTitle);

        if (category.isPresent()) {
            throw new ResourceAlreadyExistsException(
                    String.format("Категорія товару %s вже існує.", normalizedTitle)
            );
        }

        ProductCategory newCategory = new ProductCategory(normalizedTitle, issuer);
        categoryRepository.save(newCategory);

        return CategoryResponse.toResponse(newCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(
            Short id,
            CategoryRequest dto
    ) {
        Validator.validateString(dto.title(), "Назва категорії");
        String normalizedTitle = dto.title().trim().toUpperCase(Locale.ROOT);

        ProductCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії товару з ідентифікатором %d не існує.", id)
                ));

        if (productRepository.existsByCategory_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо редагувати категорію, оскільки вона використовується товарами."
            );
        }

        category.setTitle(normalizedTitle);

        return CategoryResponse.toResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Short id) {
        Validator.validateNumber(id);
        return categoryRepository.findById(id)
                .map(CategoryResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії з ідентифікатором %d не існує.", id)
                ));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAlLCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::toResponse)
                .toList();
    }


    @Transactional
    public void deleteCategory(Short id) {
        ProductCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."
                ));

        if (productRepository.existsByCategory_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо видалити категорію, оскільки вона використовується товарами."
            );
        }

        categoryRepository.delete(category);
    }

    @Transactional
    public UnitMeasureResponse createUnitMeasure(
            UnitMeasureRequest dto
    ) {
        Validator.validateString(dto.measureName(), "Назва одиниці виміру");
        Validator.validateString(dto.measureSymbol(), "Символ одиниці виміру");

        String normalizedName = dto.measureName().trim().toUpperCase(Locale.ROOT);
        String normalizedSymbol = dto.measureSymbol().trim().toLowerCase(Locale.ROOT);

        if (measureRepository.existsByMeasureNameOrMeasureSymbol(normalizedName, normalizedSymbol)) {
            throw new ResourceAlreadyExistsException(
                    String.format("Одиниця виміру %s (%s) вже існує.",
                            normalizedName, normalizedSymbol)
            );
        }

        UnitMeasure measure = new UnitMeasure(
                normalizedName, normalizedSymbol
        );

        measureRepository.save(measure);
        return UnitMeasureResponse.toResponse(measure);
    }

    @Transactional
    public UnitMeasureResponse updateUnitMeasure(
            Short id,
            UnitMeasureRequest dto
    ) {
        Validator.validateString(dto.measureName(), "Назва одиниці виміру");
        Validator.validateString(dto.measureSymbol(), "Символ одиниці виміру");

        String normalizedName = dto.measureName().trim().toUpperCase(Locale.ROOT);
        String normalizedSymbol = dto.measureSymbol().trim().toLowerCase(Locale.ROOT);

        UnitMeasure unitMeasure = measureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру %s (%s) не існує.",
                                normalizedName, normalizedSymbol)
                ));

        if (productRepository.existsByUnitMeasure_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо редагувати одиницю виміру, оскільки вона використовується товарами."
            );
        }

        unitMeasure.updateUnitMeasure(normalizedName, normalizedSymbol);

        return UnitMeasureResponse.toResponse(unitMeasure);
    }

    @Transactional(readOnly = true)
    public List<UnitMeasureResponse> getAllUnitMeasures() {
        return measureRepository.findAll().stream()
                .map(UnitMeasureResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UnitMeasureResponse findUnitMeasureById(Short id) {
        Validator.validateNumber(id);
        return measureRepository.findById(id)
                .map(UnitMeasureResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру за ідентифікатором %d не існує.", id)
                ));
    }

    @Transactional
    public void deleteUnitMeasure(Short id) {
        Validator.validateNumber(id);
        UnitMeasure measure = measureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю виміру не знайдено."
                ));

        if (productRepository.existsByUnitMeasure_Id(id)) {
            throw new ResourceInUseException(
                    "Неможливо видалити одиницю виміру, оскільки вона використовується товарами."
            );
        }

        measureRepository.delete(measure);
    }
}
