package org.ims.inventory.inventory.service;

import lombok.AllArgsConstructor;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.inventory.domain.Product;
import org.ims.inventory.inventory.domain.ProductCategory;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.inventory.dto.ProductDTO;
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
     * @param issuerId користувач, що здійснює реєстрацію товару
     */

    @Transactional
    public void createProduct(
            ProductDTO.ProductRequest dto,
            Integer issuerId
    ) {

        Account issuer = accounts.getReferenceById(issuerId);

        ProductCategory category = categories.findByTitle(dto.categoryTitle())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категорію товару не знайдено."));

        UnitMeasure unitMeasure = unitMeasures.findByMeasureName(dto.unitMeasureName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Одиницю вимірювання не знайдено."
                ));

        if (products.existsBySku(dto.sku())) {
            throw new ResourceAlreadyExistsException(
                    "Товар з ідентифікатором " + dto.sku() + " вже існує."
            );
        }

        products.save(
                new Product(
                        dto.name(),
                        dto.sku().toLowerCase(),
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
                ));
    }

    @Transactional(readOnly = true)
    public List<ProductDTO.ProductResponse> getAllProducts() {
        return products.findAll()
                .stream()
                .map(ProductDTO.ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProductDTO.ProductResponse> getProductBySku(String sku) {
        return products.findBySku(sku)
                .stream()
                .map(ProductDTO.ProductResponse::from)
                .findFirst();
    }

    @Transactional
    public ProductDTO.ProductResponse updateProduct(String sku,
                                                    ProductDTO.ProductRequest request,
                                                    Account issuer
    ) {
        Product product = products.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException(
                "Продукт не знайдено за ідентифікатором " + sku));


    }
}
