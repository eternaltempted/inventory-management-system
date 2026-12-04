package org.ims.inventory.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.ims.inventory.common.model.UnitMeasure;
import org.ims.inventory.inventory.domain.Product;
import org.ims.inventory.inventory.domain.ProductCategory;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.dto.ProductDTO;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.inventory.repository.ProductCategoryRepository;
import org.ims.inventory.inventory.repository.ProductRepository;
import org.ims.inventory.inventory.repository.UnitMeasureRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final UnitMeasureRepository unitMeasureRepository;

    /**
     * Створення товару в базі даних застосунку з перевіркою категорії та одиниці вимірювання на існування в записах таблиць бази даних.
     * У разі, якщо одиниця вимірювання або категорія товару не існує в системі, запис для них створюється автоматично.
     * @param dto товар, що реєструється в системі (DTO-модель)
     * @param issuer користувач, що здійснює реєстрацію товару
     */

    @Transactional
    public void createProduct(
            ProductDTO dto,
            Account issuer
    ) {

        if (productRepository.existsBySku(dto.sku())) {
            throw new ResourceAlreadyExistsException(
                    "Товар з ідентифікатором " + dto.sku() + " вже існує."
            );
        }

        ProductCategory category = this.findOrCreateCategory(
                dto.categoryTitle(), issuer
        );

        UnitMeasure measure = this.findOrCreateUnitMeasure(
                dto.unitMeasureName(), dto.unitMeasureSymbol()
        );

        productRepository.save(
                new Product(
                        dto.name(),
                        dto.sku(),
                        dto.description(),
                        category,
                        measure,
                        dto.unitPrice(),
                        dto.abcClassification(),
                        dto.isFragile(),
                        dto.isTemperatureSensitive(),
                        dto.containsToxicSubstance(),
                        dto.requiresExpiryControl(),
                        issuer
                ));
    }

    /**
     * Пошук або створення категорії на основі її назви.
     * Якщо категорію не було знайдено, вона автоматично створюється в базі даних.
     * @param categoryTitle назва категорії товару
     * @param issuer користувач, що здійснює операцію створення або пошуку категорії
     * @return створений екземпляр категорії товару або результат виконання запиту пошуку категорії в базі даних, якщо категорія існує.
     */
    public ProductCategory findOrCreateCategory(
            String categoryTitle,
            Account issuer
    ) {
        return categoryRepository
                .findByTitle(categoryTitle)
                .orElseGet(() -> {
                    ProductCategory category =
                            new ProductCategory(
                                    categoryTitle,
                                    issuer
                            );

                    return categoryRepository.save(category);
                });
    }

    /**
     * Пошук або створення одиниці вимірювання товару на основі її назви.
     * Якщо одиницю вимірювання не було знайдено, запис створюється в базі даних під час створення товару.
     * @param measureName назва одиниці вимірювання
     * @param measureSymbol символ одиниці вимірювання
     * @return створений екземпляр одиниці вимірювання або результат виконання запиту
     * пошуку одиниці вимірювання в базі даних, якщо вона існує.
     */
    public UnitMeasure findOrCreateUnitMeasure(
            String measureName,
            String measureSymbol
    ) {
        return unitMeasureRepository
                .findByMeasureName(measureName)
                .orElseGet(() -> {
                    UnitMeasure unitMeasure =
                            new UnitMeasure(
                                    measureName,
                                    measureSymbol
                            );

                    return unitMeasureRepository.save(unitMeasure);
                });
    }

}
