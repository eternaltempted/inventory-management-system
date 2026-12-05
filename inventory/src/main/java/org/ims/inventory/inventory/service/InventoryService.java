package org.ims.inventory.inventory.service;

import lombok.AllArgsConstructor;
import org.ims.inventory.common.exception.ImmutableFieldException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.inventory.model.Product;
import org.ims.inventory.inventory.model.ProductCategory;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.inventory.dto.InventoryDTO.*;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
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
public class ProductService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final UnitMeasureRepository measureRepository;
    private final AccountRepository accounts;

    /**
     * Створення товару в базі даних застосунку з перевіркою категорії та одиниці вимірювання на існування в записах таблиць бази даних.
     * У разі, якщо одиниця вимірювання або категорія товару не існує в системі, запис для них створюється автоматично.
     * @param dto товар, що реєструється в системі (DTO-модель)
     */
    @Transactional
    public ProductResponse createProduct(
            ProductRequest dto,
            Integer accountId
    ) {
        Account issuer = accounts.getReferenceById(accountId);
        String sku = dto.sku().trim().toUpperCase();


        ProductCategory category = categories.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."
                ));

        UnitMeasure unitMeasure = measureRepository.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        if (products.existsBySku(sku)) {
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

        products.save(product);

        return ProductResponse.toResponse(product);
    }

    /**
     * Оновлення інформації про товар у підприємстві.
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

        if (!dto.sku().trim().toUpperCase().equals(product.getSku())) {
            throw new ImmutableFieldException(
                    "Ідентифікатор товару не може бути змінено."
            );
        }

        ProductCategory category = categories.findById(dto.categoryId())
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
        List<Product> productList = products.findAll();

        return productList.stream()
                .map(ProductResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findProductBySku(String sku) {
        Validator.validateString(sku, "Код товару");
        String formattedSku = sku.trim().toUpperCase();
        return products.findBySku(formattedSku)
                .map(ProductResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Товару з кодом %s не існує.", formattedSku)
                ));
    }

    @Transactional
    public CategoryResponse createCategory(
            String categoryTitle,
            Integer accountId
    ) {
        Validator.validateString(categoryTitle, "Категорія товару");

        Account issuer = accounts.getReferenceById(accountId);
        String normalizedTitle = categoryTitle.trim().toUpperCase();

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

    @Transactional(readOnly = true)
    public CategoryResponse findCategoryByTitle(String categoryTitle) {
        Validator.validateString(categoryTitle, "Категорія товару");
        String normalizedTitle = categoryTitle.trim().toUpperCase();
        return categories.findByTitle(normalizedTitle)
                .map(CategoryResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Категорії %s не існує.", normalizedTitle)
                ));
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

    @Transactional(readOnly = true)
    public UnitMeasureResponse findUnitMeasureByName(String name) {
        Validator.validateString(name, "Назва одиниці виміру");
        String normalizedName = name.trim().toUpperCase(Locale.ROOT);
        return measureRepository.findByMeasureName(normalizedName)
                .map(UnitMeasureResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Одиниці виміру %s не існує.", normalizedName)
                ));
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

        unitMeasure.updateUnitMeasure(normalizedName, normalizedSymbol);

        return UnitMeasureResponse.toResponse(unitMeasure);
    }
}
