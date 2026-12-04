package org.ims.inventory.repository;

import org.ims.inventory.user.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    /**
     * Запит на пошук зареєстрованого користувача за його електронною поштою
     * @param emailAddress електронна пошта користувача
     * @return зареєстрований акаунт користувача системи
     */
    @Query(nativeQuery = true, value = """
        SELECT c.*
        FROM account c
        INNER JOIN actor u ON u.id = c.actor_id
        WHERE u.email_address = :email;
    """)
    Optional<Account> findAccountByEmailAddress(String emailAddress);
}
