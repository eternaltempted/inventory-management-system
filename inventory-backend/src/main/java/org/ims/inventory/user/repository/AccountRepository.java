package org.ims.inventory.user.repository;

import org.ims.inventory.user.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Інтерфейс, що надає доступ до акаунтів користувачів підприємства
 * для операцій читання, збереження, редагування та видалення.
 */
public interface AccountRepository extends JpaRepository<Account, Integer> {

    /**
     * Запит на пошук зареєстрованого користувача за його електронною поштою.
     *
     * @param emailAddress електронна пошта користувача
     * @return зареєстрований акаунт користувача системи
     */
    @Query(nativeQuery = true, value = """
        SELECT c.*
        FROM account c
        INNER JOIN actor u ON u.id = c.actor_id
        WHERE u.email_address = :email;
    """)
    Optional<Account> findAccountByEmailAddress(
            @Param("email") String emailAddress);

    /**
     * Запит на пошук користувача за його унікальним ідентифікатором в таблиці акторів системи IMS.
     * @param id унікальний ідентифікатор актора
     * @return <code>Optional</code>, якщо запис може бути відсутнім у базі даних (зареєстрований акаунт користувача системи)
     */
    Optional<Account> findByActor_Id(Integer id);
}
