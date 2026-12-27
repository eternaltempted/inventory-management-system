package org.ims.inventory.receipt.outbound.repository;

import org.ims.inventory.receipt.outbound.domain.OutboundReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Інтерфейс, що надає доступ до прибуткових накладних підприємства для операцій
 * читання, збереження, редагування та видалення.
 */
public interface OutboundReceiptRepository extends JpaRepository<OutboundReceipt, Long> {

    /**
     * Перевірка існування видаткової накладної за назвою.
     * @param title назва накладної
     * @return <code>true</code>, якщо накладна існує, інакше - <code>false</code>
     */
    boolean existsByTitle(String title);

    @EntityGraph(attributePaths = {"counterparty"})
    @Query(
            """
            SELECT outr FROM OutboundReceipt outr
            WHERE :search = ''
                   OR CAST(outr.id AS string) ILIKE CONCAT('%', :search, '%')
                   OR CAST(outr.currentStatus AS string) ILIKE CONCAT('%', :search, '%')
                   OR CAST(outr.deliveredAt AS string) ILIKE CONCAT('%', :search, '%')
                   OR CAST(outr.totalSumWithoutVat AS string) ILIKE CONCAT('%', :search, '%')
                   OR CAST(outr.totalSumWithVat AS string) ILIKE CONCAT('%', :search, '%')
                   OR outr.title ILIKE CONCAT('%', :search, '%')
            """
    )
    Page<OutboundReceipt> findBySearch(String search, Pageable pageable);
}