package org.ims.inventory.common.repository;

import org.ims.inventory.common.domain.VatRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

/**
 * Інтерфейс, що надає доступ до відсотків ПДВ для операцій читання, збереження, редагування та видалення.
 */
public interface VatRateRepository extends JpaRepository<VatRate, BigDecimal> {
}
