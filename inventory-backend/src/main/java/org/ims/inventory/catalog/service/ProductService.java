package org.ims.inventory.catalog.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.repository.UnitMeasureRepository;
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
import org.ims.inventory.catalog.repository.CategoryRepository;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * Клас-сервіс для керування товарними позиціями підприємства.
 * Використовується REST-контролером <code>ProductController</code> для доступу до бази даних для отримання інформації
 * з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@RequiredArgsConstructor
@Validated
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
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
    public Page<ProductResponse> getAllProducts(
            String search,
            Pageable pageable
    ) {
        return products.findBySearch(search, pageable)
                .map(ProductResponse::toResponse);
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
}
