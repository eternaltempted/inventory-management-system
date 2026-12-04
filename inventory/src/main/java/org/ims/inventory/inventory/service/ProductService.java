package org.ims.inventory.inventory.service;

import lombok.AllArgsConstructor;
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
import java.util.Optional;

@Validated
@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final UnitMeasureRepository unitMeasures;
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
        String sku = dto.sku().toUpperCase();

        ProductCategory category = categories.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."));

        UnitMeasure unitMeasure = unitMeasures.findById(dto.unitMeasureId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        if (products.existsBySku(sku)) {
            throw new ResourceAlreadyExistsException(
                    "Товар з ідентифікатором " + sku + " вже існує."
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

        ProductCategory category = categories.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорії товару не знайдено."
                ));

        UnitMeasure measure = unitMeasures.findById(dto.unitMeasureId())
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

        products.save(product);

        return ProductResponse.toResponse(product);
    }

    @Transactional
    public List<ProductResponse> getAllProducts() {
        List<Product> productList = products.findAll();

        return productList.stream()
                .map(ProductResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProductResponse> findProductBySku(String sku) {
        Validator.validateString(sku, "Код товару");

        String formattedSku = sku.toUpperCase();
        Optional<Product> product = products.findBySku(formattedSku);

        if (product.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Товару з кодом " + formattedSku + " не існує."
            );
        }

        return product.stream()
                .map(ProductResponse::toResponse)
                .findFirst();
    }

    @Transactional
    public CategoryResponse createCategory(
            String categoryTitle,
            Integer accountId
    ) {
        Validator.validateString(categoryTitle, "Категорія товару");

        Account issuer = accounts.getReferenceById(accountId);
        String formattedTitle = categoryTitle.trim().toUpperCase();

        Optional<ProductCategory> category = categories.findByTitle(formattedTitle);

        if (category.isPresent()) {
            throw new ResourceAlreadyExistsException(
                    "Категорія товару " + formattedTitle + " вже існує."
            );
        }

        ProductCategory newCategory = new ProductCategory(formattedTitle, issuer);
        categories.save(newCategory);

        return CategoryResponse.toResponse(newCategory);
    }

    @Transactional(readOnly = true)
    public CategoryResponse findCategoryByTitle(String categoryTitle) {
        Validator.validateString(categoryTitle, "Категорія товару");
        String formattedTitle = categoryTitle.trim().toUpperCase();

        ProductCategory category = categories.findByTitle(formattedTitle)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорії товару " + formattedTitle + " не існує."
                ));

        return CategoryResponse.toResponse(category);
    }

    @Transactional
    public UnitMeasureResponse createUnitMeasure(
            UnitMeasureRequest dto
    ) {
        Validator.validateString(dto.measureName(), "Назва одиниці виміру");
        String formattedMeasureName = dto.measureName().toUpperCase();

        if (unitMeasures.existsByMeasureName(formattedMeasureName)) {
            throw new ResourceAlreadyExistsException(
                    "Одиниця виміру" + formattedMeasureName + " вже існує."
            );
        }

        UnitMeasure measure = new UnitMeasure(
                formattedMeasureName, dto.measureSymbol()
        );

        unitMeasures.save(measure);
        return UnitMeasureResponse.toResponse(measure);
    }


//    @Transactional
//    public ProductDTO.ProductResponse updateProduct(String sku,
//                                                    ProductDTO.ProductRequest request,
//                                                    Account issuer
//    ) {
//        Product product = products.findBySku(sku)
//                .orElseThrow(() -> new ResourceNotFoundException(
//                "Продукт не знайдено за ідентифікатором " + sku));
//
//    }
}
