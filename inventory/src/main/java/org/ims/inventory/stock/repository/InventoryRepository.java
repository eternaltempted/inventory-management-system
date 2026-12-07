package org.ims.inventory.stock.repository;

import jakarta.persistence.LockModeType;
import org.ims.inventory.stock.domain.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByBatch_Id(Long batchId);
}
