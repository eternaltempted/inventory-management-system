package org.ims.inventory.receipt.inbound.repository;

import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InboundReceiptRepository extends JpaRepository<InboundReceipt, Long> {
    boolean existsByTitle(String title);

    Optional<InboundReceipt> findById(Long id);
}
