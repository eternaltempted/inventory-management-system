package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.model.Product;
import org.ims.inventory.inventory.model.ProductBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {
    ProductBatch findByProduct(Product product);

    List<ProductBatch> findAllByProduct(Product product);
}
