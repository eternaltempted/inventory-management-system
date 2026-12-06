package org.ims.inventory.inventory.repository;

import jakarta.persistence.LockModeType;
import org.ims.inventory.inventory.model.document.InboundReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface InboundReceiptRepository extends JpaRepository<InboundReceipt, Long> {
    boolean existsByTitle(String title);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InboundReceipt> findById(Long id);
}
