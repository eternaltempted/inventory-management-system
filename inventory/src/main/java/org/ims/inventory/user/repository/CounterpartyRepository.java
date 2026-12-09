package org.ims.inventory.user.repository;

import org.ims.inventory.user.domain.Counterparty;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Інтерфейс, що надає доступ до контрагентів підприємства
 * для операцій читання, збереження, редагування та видалення.
 */
public interface CounterpartyRepository extends JpaRepository<Counterparty, Integer> {

    /**
     * Перевірка існування контрагента за його електронною поштою.
     * @param emailAddress електронна пошта контрагента
     * @return <code>true</code>, якщо контрагент є, інакше - <code>false</code>
     */
    boolean existsByEmailAddress(String emailAddress);
}