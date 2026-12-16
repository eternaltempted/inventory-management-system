package org.ims.inventory.user.repository;

import org.ims.inventory.user.domain.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Інтерфейс, що надає доступ до персональної інформації користувачів підприємства
 * для операцій читання, збереження, редагування та видалення.
 */
public interface ActorRepository extends JpaRepository<Actor, Integer> {
    /**
     * Перевірка існування користувача за його електронною поштою.
     * @param emailAddress електронна пошта користувача
     * @return <code>true</code>, якщо користувач є, інакше - <code>false</code>
     */
    boolean existsByEmailAddress(String emailAddress);

    boolean existsByPhoneNumber(String phoneNumber);
}
