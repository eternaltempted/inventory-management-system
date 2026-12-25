package org.ims.inventory.user.repository;

import org.ims.inventory.user.domain.Counterparty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.nio.channels.FileChannel;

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

    /**
     * Здійснює пошук контрагента за будь-яким атрибутом його сутності (запису в базі даних)
     * @param search пошуковий запит (може бути відсутнім)
     * @param pageable параметри сторінки
     * @return результати пошуку контрагентів
     */
    @Query(
    """
    SELECT c from Counterparty c
    WHERE :search IS NULL
        OR c.firstName ILIKE CONCAT('%', :search, '%')
        OR c.surname ILIKE CONCAT('%', :search, '%')
        OR c.emailAddress ILIKE CONCAT('%', :search, '%')
        OR c.phoneNumber ILIKE LOWER(CONCAT('%', :search, '%'))
        OR c.streetAddress ILIKE CONCAT('%', :search, '%')
        OR c.city ILIKE CONCAT('%', :search, '%')
        OR c.postalCode ILIKE CONCAT('%', :search, '%')
        OR c.district ILIKE CONCAT('%', :search, '%')
        OR c.region ILIKE CONCAT('%', :search, '%')
        OR c.companyName ILIKE CONCAT('%', :search, '%')
        OR CAST(c.id AS string) LIKE CONCAT('%', :search, '%')
    """
    )
    Page<Counterparty> findBySearch(String search, Pageable pageable);
}