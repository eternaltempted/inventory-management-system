package org.ims.inventory.receipt.inbound.repository;

import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem.InboundReceiptItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboundReceiptItemRepository extends JpaRepository<InboundReceiptItem, InboundReceiptItemId> {
    List<InboundReceiptItem> findAllByInboundReceipt_Id(Long inboundReceiptId);

    List<InboundReceiptItem> id(InboundReceiptItemId id);
}
