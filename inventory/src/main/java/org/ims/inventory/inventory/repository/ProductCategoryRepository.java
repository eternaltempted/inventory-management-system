package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.domain.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Integer> {
    Optional<ProductCategory> findByTitle(String title);

    boolean existsByTitle(String title);
}
