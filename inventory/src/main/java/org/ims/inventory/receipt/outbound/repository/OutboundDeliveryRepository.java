package org.ims.inventory.receipt.outbound.repository;

import org.ims.inventory.receipt.outbound.domain.OutboundDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboundDeliveryRepository extends JpaRepository<OutboundDelivery, Long> {
}