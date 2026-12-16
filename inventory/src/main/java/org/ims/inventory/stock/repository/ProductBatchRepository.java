package org.ims.inventory.stock.repository;

import org.ims.inventory.stock.domain.ProductBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Інтерфейс, що надає доступ до партій товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {

    /**
     * Здійснення пошуку партії товару за прив'язкою до конкретної товарної позиції за її унікальним ідентифікатором.
     * @param productId унікальний ідентифікатор товару
     * @return <code>true</code>, якщо товар прив'язаний до партії, інакше - <code>false</code>
     */
    boolean existsByProduct_Id(Long productId);

    /**
     * Здійснення пошуку усіх партій конкретної товарної позиції за
     * її унікальним ідентифікатором, відсортованих за терміном придатності в порядку спадання
     * для забезпечення FEFO (First Expired, First Out).
     * @param productId унікальний ідентифікатор продукції
     * @return список партій товарної позиції у порядку спадання за терміном придатності
     */
    List<ProductBatch> findAllByProduct_IdOrderByExpiryDateAsc(Long productId);

    /**
     * Заборона повторного додавання комбінації товару та номера партії в межах однієї накладної.
     * @param productId унікальний ідентифікатор товару
     * @param batchNumber код партії товару
     * @return <code>true</code>, якщо існує, інакше - <code>false</code>
     */
    boolean existsByProduct_IdAndBatchNumber(Long productId, String batchNumber);
}
