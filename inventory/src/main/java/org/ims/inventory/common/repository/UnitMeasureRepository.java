package org.ims.inventory.common.repository;

import org.ims.inventory.catalog.domain.UnitMeasure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UnitMeasureRepository extends JpaRepository<UnitMeasure, Short> {
    Optional<UnitMeasure> findByMeasureName(String measureName);

    boolean existsByMeasureName(String measureName);

    boolean existsByMeasureNameOrMeasureSymbol(String measureName, String measureSymbol);
}
