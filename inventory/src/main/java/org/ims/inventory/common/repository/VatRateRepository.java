package org.ims.inventory.common.repository;

import org.ims.inventory.common.domain.VatRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface VatRateRepository extends JpaRepository<VatRate, BigDecimal> {
    VatRate findByRate(BigDecimal rate);
}
