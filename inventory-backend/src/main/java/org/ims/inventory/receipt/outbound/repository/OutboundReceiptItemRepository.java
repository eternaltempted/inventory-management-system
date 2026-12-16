package org.ims.inventory.receipt.outbound.repository;

import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem;
import org.ims.inventory.receipt.outbound.domain.OutboundReceiptItem.OutboundReceiptItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Інтерфейс, що надає доступ до товарних позицій видаткових накладних підприємства для операцій
 * читання, збереження, редагування та видалення.
 */
public interface OutboundReceiptItemRepository extends JpaRepository<OutboundReceiptItem, OutboundReceiptItemId> {

    /**
     * Здійснення пошуку усіх товарних позицій видаткової накладної
     * за унікальним ідентифікатором.
     * @param outboundReceiptId унікальний ідентифікатор накладної
     * @return список товарних позицій
     */
    List<OutboundReceiptItem> findAllByOutboundReceipt_Id(Long outboundReceiptId);

    /**
     * Перевірка використання відсотка ПДВ хоча б однією
     * товарною позицією для його видалення із системи.
     * @param vatPercentageRate відсоток ПДВ
     * @return <code>true</code>, якщо використовується, інакше - <code>false</code>
     */
    boolean existsByVatPercentage_Rate(BigDecimal vatPercentageRate);
}
