package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.model.document.InboundReceiptItem;
import org.ims.inventory.inventory.model.document.InboundReceiptItem.InboundReceiptItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboundReceiptItemRepository extends JpaRepository<InboundReceiptItem, InboundReceiptItemId> {
    List<InboundReceiptItem> findAllByInboundReceipt_Id(Long inboundReceiptId);

    List<InboundReceiptItem> id(InboundReceiptItemId id);
}
