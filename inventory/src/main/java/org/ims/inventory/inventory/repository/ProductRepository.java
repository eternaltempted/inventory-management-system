package org.ims.inventory.repository;

import org.ims.inventory.inventory.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Інтерфейс, що надає доступ до таблиці товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
}