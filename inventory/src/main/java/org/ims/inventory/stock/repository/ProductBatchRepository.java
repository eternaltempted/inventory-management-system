package org.ims.inventory.stock.repository;

import org.ims.inventory.stock.domain.ProductBatch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {
    boolean existsByProduct_Id(Long productId);
}
