package org.ims.inventory.receipt.outbound.repository;

import org.ims.inventory.receipt.outbound.domain.OutboundReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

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
}