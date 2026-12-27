package org.ims.inventory.receipt.inbound.repository;

import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * Інтерфейс, що надає доступ до прибуткових накладних підприємства для операцій
 * читання, збереження, редагування та видалення.
 */
public interface InboundReceiptRepository extends JpaRepository<InboundReceipt, Long> {

    /**
     * Перевірка існування прибуткової накладної за її назвою.
     * @param title назва прибуткової накладної
     * @return <code>true</code>, якщо прибуткова накладна існує, інакше - <code>false</code>
     */
    boolean existsByTitle(String title);

    /**
     * Пошук конкретної накладної за унікальним ідентифікатором
     * @param id унікальний ідентифікатор накладної
     * @return <code>Optional</code>, що може свідчити про відсутність накладної,
     * інакше - <code>InboundReceipt</code>
     */
    Optional<InboundReceipt> findById(Long id);

    /**
     * Перевірка існування хоча б однієї прибуткової накладної за контрагентом.
     * @param counterpartyId унікальний ідентифікатор контрагента
     * @return <code>true</code>, якщо контрагент має історію, інакше - <code>false</code>
     */
    boolean existsByCounterparty_Id(Integer counterpartyId);

    @EntityGraph(attributePaths = {"counterparty"})
    @Query(
      """
      SELECT ir FROM InboundReceipt ir
      WHERE :search IS NULL
             OR CAST(ir.id AS string) ILIKE CONCAT('%', :search, '%')
             OR CAST(ir.currentStatus AS string) ILIKE CONCAT('%', :search, '%')
             OR CAST(ir.deliveredAt AS string) ILIKE CONCAT('%', :search, '%')
             OR CAST(ir.totalSumWithoutVat AS string) ILIKE CONCAT('%', :search, '%')
             OR CAST(ir.totalSumWithVat AS string) ILIKE CONCAT('%', :search, '%')
             OR ir.title ILIKE CONCAT('%', :search, '%')
      """
    )
    Page<InboundReceipt> findBySearch(String search, Pageable pageable);
}
