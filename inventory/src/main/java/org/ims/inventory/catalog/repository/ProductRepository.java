package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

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
}