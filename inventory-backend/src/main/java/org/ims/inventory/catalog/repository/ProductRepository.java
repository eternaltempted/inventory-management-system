package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Інтерфейс, що надає доступ до таблиці товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Перевіряє наявність товару за його унікальним кодом (SKU).
     * @param sku унікальний код товару
     * @return <code>true</code>, якщо існує, інакше - <code>false</code>
     */
    boolean existsBySku(String sku);

    /**
     * Перевіряє наявність товару за прив'язкою до категорії.
     * @param categoryId унікальний ідентифікатор категорії
     * @return <code>true</code>, якщо існує, інакше - <code>false</code>
     */
    boolean existsByCategory_Id(Short categoryId);

    /**
     * Перевіряє наявність товару за прив'язкою до одиниці виміру.
     * @param unitMeasureId унікальний ідентифікатор одиниці виміру
     * @return <code>true</code>, якщо існує, інакше - <code>false</code>
     */
    boolean existsByUnitMeasure_Id(Short unitMeasureId);

    @EntityGraph(attributePaths = {"category", "unitMeasure"})
    @Query(
            """
            SELECT p FROM Product p
            WHERE :search IS NULL
                OR CAST(p.id AS string) ILIKE CONCAT('%', :search, '%')
                OR p.sku ILIKE CONCAT('%', :search, '%')
                OR p.name ILIKE CONCAT('%', :search, '%')
                OR p.description ILIKE CONCAT('%', :search, '%')
                OR CAST(p.unitPrice AS string) ILIKE CONCAT('%', :search, '%')
            """
    )
    Page<Product> findBySearch(String search, Pageable pageable);
}