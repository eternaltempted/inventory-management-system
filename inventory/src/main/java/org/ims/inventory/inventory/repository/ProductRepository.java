package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.domain.Product;
import org.ims.inventory.inventory.dto.ProductDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс, що надає доступ до таблиці товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);

    Optional<Product> findBySku(String sku);
}