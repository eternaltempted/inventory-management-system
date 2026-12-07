package org.ims.inventory.user.repository;

import org.ims.inventory.user.domain.Counterparty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CounterpartyRepository extends JpaRepository<Counterparty, Integer> {
    Integer id(Integer id);

    boolean existsByEmailAddress(String emailAddress);
}