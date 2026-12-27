package org.ims.inventory.stock.repository;

import jakarta.persistence.LockModeType;
import org.ims.inventory.stock.domain.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс, що надає доступ до інвентарю підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Здійснення пошуку інвентаризаційного запису за його унікальним ідентифікатором партії
     * <p>
     * Метод використовує <code>PESSIMISTIC_WRITE</code> (песимістичне блокування) для блокування запису в межах однієї транзакції
     * та заборони відтворення нових транзакцій, допоки поточну не буде завершено.
     * @param batchId унікальний ідентифікатор партії
     * @return <code>Optional</code>, якщо результат може бути порожнім, або інвентаризаційний запис
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByBatch_Id(Long batchId);

    /**
     * Здійснення пошуку інвентаризаційного запису за унікальним ідентифікатором партії.
     * Метод не застосовує песимістичне блокування.
     * @param batchId унікальний ідентифікатор партії
     * @return <code>Optional</code>, якщо результат може бути порожнім, або інвентаризаційний запис
     */
    Optional<Inventory> findByBatchId(Long batchId);

    /**
     * Здійснення пошуку усіх інвентаризаційних записів, включно з партіями
     * та товарними позиціями.
     * @return отриманий список записів
     */
    @Query("""
    SELECT i
    FROM Inventory i
    JOIN FETCH i.batch b
    JOIN FETCH b.product p
    WHERE :search = ''
       OR b.batchNumber ILIKE CONCAT('%', :search, '%')
       OR p.name ILIKE CONCAT('%', :search, '%')
       OR p.sku ILIKE CONCAT('%', :search, '%')
    """)
    Page<Inventory> findBySearch(String search, Pageable pageable);

    @Deprecated
    @Query("select i from Inventory i join fetch i.batch b join fetch b.product")
    List<Inventory> findAllWithBatchAndProduct();
}
