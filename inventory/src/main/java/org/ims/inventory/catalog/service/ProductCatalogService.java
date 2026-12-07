package org.ims.inventory.catalog.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.*;
import org.ims.inventory.catalog.domain.UnitMeasure;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.catalog.domain.Product;
import org.ims.inventory.catalog.domain.ProductCategory;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.catalog.dto.ProductCatalogDTO.*;
import org.ims.inventory.catalog.repository.ProductCategoryRepository;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.common.repository.UnitMeasureRepository;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Validated
public class ProductCatalogService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final UnitMeasureRepository measures;
    private final AccountRepository accounts;
    private final ProductBatchRepository batches;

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
        Account issuer = accounts.getReferenceById(accountId);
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

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return products.findAll().stream()
                .map(ProductResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Validator.validateObject(id, "Ідентифікатор товару");
        return products.findById(id)
                .map(ProductResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з ідентифікатором %d не існує.", id)
                ));
    }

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

    @Transactional
    public CategoryResponse createCategory(
            String categoryTitle,
            Integer accountId
    ) {
        Validator.validateString(categoryTitle, "Категорія товару");

        Account issuer = accounts.getReferenceById(accountId);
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

    @Transactional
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

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Short id) {
        Validator.validateNumber(id);
        return categories.findById(id)
                .map(CategoryResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії з ідентифікатором %d не існує.", id)
                ));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAlLCategories() {
        return categories.findAll().stream()
                .map(CategoryResponse::toResponse)
                .toList();
    }


    @Transactional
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

    @Transactional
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

    @Transactional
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

    @Transactional(readOnly = true)
    public List<UnitMeasureResponse> getAllUnitMeasures() {
        return measures.findAll().stream()
                .map(UnitMeasureResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UnitMeasureResponse getUnitMeasureById(Short id) {
        Validator.validateNumber(id);
        return measures.findById(id)
                .map(UnitMeasureResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру за ідентифікатором %d не існує.", id)
                ));
    }

    @Transactional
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
