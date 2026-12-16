package org.ims.inventory.common.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.repository.VatRateRepository;
import org.ims.inventory.receipt.inbound.repository.InboundReceiptItemRepository;
import org.ims.inventory.receipt.outbound.repository.OutboundReceiptItemRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Клас-сервіс для керування відсотками податків на додатну вартість (ПДВ).
 * Використовується REST-контролером <code>VatRateController</code> для доступу до бази даних для отримання інформації
 * з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 * <p>
 * Сервіс використовує <code>@Cacheable</code> та <code>@EnableCaching</code> для реалізації кешу та зменшення кількості запитів безпосередньо до БД,
 * проте при додаванні нового запису до таблиці бази даних,
 * кеш очищається і записується при наступному запиті на отримання записів через відповідні методи після збереження запису.
 * @see VatRate
 * @see VatRateRepository
 */
@Service
@EnableCaching
@Validated
@RequiredArgsConstructor
public class VatRateService {

    private final VatRateRepository rateRepository;
    private final InboundReceiptItemRepository inboundItems;
    private final OutboundReceiptItemRepository outboundItems;

    /**
     * Створює запис про відсоток ПДВ у базі даних застосунку.
     * <p>
     * У разі наявності схожого запису у таблиці, метод ігнорує збереження запису та викидає помилку-виняток про наявний дублікат в базі даних.
     * <p>
     * При створенні нового запису, попередньо створений контейнер кешу очищається з використанням анотації <code>@CacheEvict</code>,
     * що забезпечує актуальність збереженого кешу під час виконання запитів на отримання відсотків ПДВ.
     * @param rate відсоток ПДВ (обмежується від 0 до 100).
     * @return створений екземпляр відсотка ПДВ в базі даних
     */
    @CacheEvict(value = "rates", allEntries = true)
    @Transactional
    public VatRate create(
            BigDecimal rate
    ) {

        if (rate.signum() < 0 || rate.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessRuleViolationException(
                    "Значення відсотку ПДВ має бути у діапазоні від 0 до 100."
            );
        }

        if (rateRepository.existsById(rate)) {
            throw new BusinessRuleViolationException(
                    String.format("Відсоток ПДВ (%s) вже існує в довіднику.", rate)
            );
        }

        return rateRepository.save(
                new VatRate(rate)
        );
    }

    /**
     * Відображає весь список відсотків, що є в базі даних у порядку спадання (<code>DESC</code>).
     * Метод створює контейнер кешу (через <code>@Cacheable</code>) та зберігає усі записи, що були отримані у разі виконання методу.<p>
     * Кеш оновлюється при подальшому додаванні нового запису до довідника відсотків ПДВ, де потім,
     * під час виклику метода кеш записується знову та надає актуальні дані з БД.
     * @return список відсотків у порядку спадання
     */
    @Cacheable(value="rates")
    @Transactional(readOnly = true)
    public List<BigDecimal> getRates() {
        return rateRepository.findAll()
                .stream()
                .map(VatRate::getRate)
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    /**
     * Видаляє відсоток ПДВ з бази даних.
     * <p>
     * У разі якщо відсоток використовується наявними документами підприємства, наприклад,
     * прибутковою накладною для реєстрації партії продукції, операція скасовується та
     * виникає виняток під час спроби видалення запису.
     * @param rate відсоток ПДВ
     */
    @Transactional
    @CacheEvict(value = "rates", allEntries = true)
    public void delete(
            BigDecimal rate
    ) {
        VatRate r = rateRepository.findById(rate)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Відсоток ПДВ не знайдено."
                ));

        // todo: add outbound items!!!!
        if (inboundItems.existsByVatPercentage_Rate(rate) || outboundItems.existsByVatPercentage_Rate(rate)) {
            throw new BusinessRuleViolationException(
                    "Відсоток ПДВ не може бути видалено, оскільки він використовується іншими документами."
            );
        }

        rateRepository.delete(r);
    }



}
