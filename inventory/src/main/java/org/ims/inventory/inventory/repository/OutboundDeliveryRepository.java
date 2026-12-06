package org.ims.inventory.inventory.repository;

import org.ims.inventory.inventory.model.document.OutboundDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboundDeliveryRepository extends JpaRepository<OutboundDelivery, Long> {
}
