package org.ims.inventory.user.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceInUseException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptRepository;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.repository.CounterpartyRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * Клас-сервіс для керування записами контрагентів з визначеною бізнес-логікою, нормалізацією даних
 * Використовується REST-контролером <code>CounterpartyController</code> для доступу до бази даних для отримання інформації
 * про контрагентів з можливістю повноцінного керування записами БД.
 * <p>
 * Сервіс використовує <code>@Cacheable</code> та <code>@EnableCaching</code> для реалізації кешу та зменшення кількості запитів безпосередньо до БД,
 * проте при додаванні нового запису до таблиці бази даних,
 * кеш очищається і записується при наступному запиті на отримання записів через відповідні методи після збереження запису.
 */
@Service
@Validated
@RequiredArgsConstructor
@EnableCaching
public class CounterpartyService {

    private final CounterpartyRepository counterpartyRepository;
    private final InboundReceiptRepository inboundReceiptRepository;

    /**
     * Створення запису контрагента з попередньою нормалізацією даних.
     * Знищує попередньо створений кеш для контрагентів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>.
     * @param dto екземпляр контрагента
     * @return DTO створеного контрагента з даними, збереженими в базі даних
     */
    @CacheEvict(value = "counterparties", allEntries = true)
    @Transactional
    public CounterpartyResponse create(
            CounterpartyRequest dto
    ) {

        String firstName = FieldNormalizer.toSentenceCase(dto.firstName());
        String surname = FieldNormalizer.toSentenceCase(dto.surname());
        String city = FieldNormalizer.toSentenceCase(dto.city());
        String region = FieldNormalizer.toSentenceCase(dto.region());
        String district = FieldNormalizer.toSentenceCase(dto.district());

        if (counterpartyRepository.existsByEmailAddress(dto.emailAddress())) {
            throw new ResourceAlreadyExistsException(
                    String.format("Контрагент з адресою %s вже існує.", dto.emailAddress())
            );
        }

        Counterparty counterparty = new Counterparty(
                firstName,
                surname,
                dto.companyName(),
                dto.phoneNumber(),
                dto.emailAddress(),
                city,
                region,
                district,
                dto.postalCode(),
                dto.streetAddress()
        );

        counterpartyRepository.save(counterparty);

        return CounterpartyResponse.toResponse(counterparty);
    }

    /**
     * Отримання запису контрагента за унікальним ідентифікатором
     *
     * @param id унікальний ідентифікатор контрагента
     * @return DTO контрагента з даними, збереженими в базі даних
     */
    @Transactional(readOnly = true)
    public CounterpartyResponse getCounterpartyById(
            Integer id
    ) {
        Validator.validateNumber(id);
        return counterpartyRepository.findById(id)
                .map(CounterpartyResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));
    }

    /**
     * Отримання списку усіх контрагентів із застосуванням пагінації
     * (обмеження кількості записів, що повертаються)
     * @param pageable параметри запиту сторінки даних
     * @return список контрагентів з метаданими про елементи, сторінки та загальний розмір
     */
    @Cacheable(value = "counterparties")
    @Transactional(readOnly = true)
    public Page<CounterpartyResponse> getAll(String search, Pageable pageable) {
        return counterpartyRepository.findBySearch(search, pageable)
                .map(CounterpartyResponse::toResponse);
    }

    /**
     * Оновлення запису контрагента за унікальним ідентифікатором
     * Знищує попередньо створений кеш для контрагентів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>.
     * @param id унікальний ідентифікатор контрагента
     * @param dto екземпляр контрагента з оновленою інформацією
     * @return DTO контрагента з даними, збереженими в базі даних
     */
    @Transactional
    @CacheEvict(value = "counterparties", allEntries = true)
    public CounterpartyResponse updateCounterparty(
            Integer id,
            CounterpartyRequest dto
    ) {
        Validator.validateNumber(id);

        String firstName = FieldNormalizer.toSentenceCase(dto.firstName());
        String surname = FieldNormalizer.toSentenceCase(dto.surname());
        String city = FieldNormalizer.toSentenceCase(dto.city());
        String region = FieldNormalizer.toSentenceCase(dto.region());
        String district = FieldNormalizer.toSentenceCase(dto.district());

        boolean isPerson = (firstName != null && !firstName.isBlank())
                || (surname != null && !surname.isBlank());
        boolean isCompany = dto.companyName() != null && !dto.companyName().isBlank();

        if (isPerson == isCompany) {
            throw new BusinessRuleViolationException(
                    "Необхідно вказати або фізичну особу, або компанію."
            );
        }

        Counterparty counterparty = counterpartyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));


        counterparty.setFullAddress(
                city,
                region,
                district,
                dto.postalCode(),
                dto.streetAddress()
        );

        counterparty.setCounterpartyName(
                firstName,
                surname,
                isPerson ? null : dto.companyName()
        );

        return CounterpartyResponse.toResponse(counterparty);
    }

    /**
     * Видаляє контрагента, якщо він не використовується в накладних.
     * Знищує попередньо створений кеш для контрагентів для забезпечення відображення
     * актуальної інформації користувачам застосунку через <code>@CacheEvict</code>.
     * @param id унікальний ідентифікатор контрагента
     */
    @Transactional
    @CacheEvict(value = "counterparties", allEntries = true)
    public void deleteCounterparty(
            Integer id
    ) {
        Validator.validateNumber(id);

        Counterparty counterparty = counterpartyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));

        if (inboundReceiptRepository.existsByCounterparty_Id(id)) {
            throw new ResourceInUseException(
                    "Видалення контрагента неможливе, оскільки він використовується в документах підприємства."
            );
        }

        counterpartyRepository.delete(counterparty);
    }
}
