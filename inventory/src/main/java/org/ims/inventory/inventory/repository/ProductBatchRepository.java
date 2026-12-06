package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.model.ProductBatch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {
}
