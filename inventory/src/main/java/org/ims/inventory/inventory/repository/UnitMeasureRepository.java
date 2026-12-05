package org.ims.inventory.inventory.repository;

import org.ims.inventory.common.model.UnitMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UnitMeasureRepository extends JpaRepository<UnitMeasure, Short> {
    Optional<UnitMeasure> findByMeasureName(String measureName);

    boolean existsByMeasureName(String measureName);

    boolean existsByMeasureNameOrMeasureSymbol(String measureName, String measureSymbol);
}
