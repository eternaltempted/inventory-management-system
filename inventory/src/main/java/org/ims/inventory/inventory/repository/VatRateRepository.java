package org.ims.inventory.inventory.repository;

import org.ims.inventory.common.model.VatRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface VatRateRepository extends JpaRepository<VatRate, BigDecimal> {
}
