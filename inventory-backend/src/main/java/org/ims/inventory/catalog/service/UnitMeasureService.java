package org.ims.inventory.catalog.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.catalog.domain.UnitMeasure;
import org.ims.inventory.catalog.dto.ProductCatalogDTO;
import org.ims.inventory.catalog.repository.ProductRepository;
import org.ims.inventory.catalog.repository.UnitMeasureRepository;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceInUseException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Клас-сервіс для керування одиницями виміру підприємства.
 * Використовується REST-контролером <code>UnitMeasureController</code> для доступу до бази даних для отримання інформації
 * з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 * <p>
 * Сервіс використовує <code>@Cacheable</code> та <code>@EnableCaching</code> для реалізації кешу та зменшення кількості запитів безпосередньо до БД,
 * проте при додаванні нового запису до таблиці бази даних,
 * кеш очищається і записується при наступному запиті на отримання записів через відповідні методи після збереження запису.
 */
@Service
@RequiredArgsConstructor
@Validated
@EnableCaching
public class UnitMeasureService {

    private final UnitMeasureRepository measures;
    private final ProductRepository products;

    /**
     * Створення одиниці виміру.<p>
     * Знищує попередньо створений кеш для одиниць виміру для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>
     * @param dto екземпляр одиниці виміру (назва та символ)
     * @return DTO створеної одиниці виміру з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value={"measures", "allMeasures"}, allEntries = true)
    public ProductCatalogDTO.UnitMeasureResponse createUnitMeasure(
            ProductCatalogDTO.UnitMeasureRequest dto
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
        return ProductCatalogDTO.UnitMeasureResponse.toResponse(measure);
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
    @CacheEvict(value={"measures", "allMeasures"}, allEntries = true)
    public ProductCatalogDTO.UnitMeasureResponse updateUnitMeasure(
            Short id,
            ProductCatalogDTO.UnitMeasureRequest dto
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

        return ProductCatalogDTO.UnitMeasureResponse.toResponse(unitMeasure);
    }


    /**
     * Здійснює пошук усіх одиниць виміру в системі з використанням пагінації та пошуку.
     * Створює контейнер кешу для одиниць виміру товарів задля забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@Cacheable</code>,
     * зменшуючи кількість викликів до бази даних.
     * @param search пошуковий запит
     * @param pageable параметри пагінації для отримання списку
     * @return DTO одиниць виміру з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "measures")
    public Page<ProductCatalogDTO.UnitMeasureResponse> getUnitMeasures(String search, Pageable pageable) {
        return measures.findBySearch(search, pageable)
                .map(ProductCatalogDTO.UnitMeasureResponse::toResponse);
    }

    /**
     * Здійснює пошук усіх одиниць виміру в системі.
     * Створює контейнер кешу для одиниць виміру товарів задля забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@Cacheable</code>,
     * зменшуючи кількість викликів до бази даних.
     * @return список усіх одиниць виміру
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "allMeasures")
    public List<ProductCatalogDTO.UnitMeasureResponse> getAllUnitMeasures() {
        return measures.findAll().stream()
                .map(ProductCatalogDTO.UnitMeasureResponse::toResponse)
                .toList();
    }

    /**
     * Здійснює пошук одиниці виміру за унікальним ідентифікатором.
     * @param id унікальний ідентифікатор одиниці виміру
     * @return DTO конкретної одиниці виміру з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    public ProductCatalogDTO.UnitMeasureResponse getUnitMeasureById(Short id) {
        Validator.validateNumber(id);
        return measures.findById(id)
                .map(ProductCatalogDTO.UnitMeasureResponse::toResponse)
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
    @CacheEvict(value={"measures", "allMeasures"}, allEntries = true)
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
