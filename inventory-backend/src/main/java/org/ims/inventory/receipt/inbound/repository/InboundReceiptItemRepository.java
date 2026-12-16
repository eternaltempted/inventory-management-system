package org.ims.inventory.receipt.inbound.repository;

import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem.InboundReceiptItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Інтерфейс, що надає доступ до товарних позицій прибуткових накладних підприємства для операцій
 * читання, збереження, редагування та видалення.
 */
public interface InboundReceiptItemRepository extends JpaRepository<InboundReceiptItem, InboundReceiptItemId> {

    /**
     * Здійснення пошуку усіх товарних позицій прибуткової накладної
     * за унікальним ідентифікатором.
     * @param inboundReceiptId унікальний ідентифікатор накладної
     * @return список товарних позицій
     */
    List<InboundReceiptItem> findAllByInboundReceipt_Id(Long inboundReceiptId);

    /**
     * Перевірка використання відсотка ПДВ хоча б однією товарною позицією для його видалення із системи.
     * @param vatPercentageRate відсоток ПДВ
     * @return <code>true</code>, якщо використовується, інакше - <code>false</code>
     */
    boolean existsByVatPercentage_Rate(BigDecimal vatPercentageRate);
}
