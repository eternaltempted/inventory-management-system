package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.model.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Short> {
    Optional<ProductCategory> findByTitle(String title);
}
