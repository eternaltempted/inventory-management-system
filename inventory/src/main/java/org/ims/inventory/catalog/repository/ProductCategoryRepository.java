package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Short> {
    Optional<ProductCategory> findByTitle(String title);
}
