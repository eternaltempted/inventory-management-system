package org.ims.inventory.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.domain.Actor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Клас-обгортка для створення екземпляра класу як екземпляр представлення користувача системи
 * для Spring Security з його повноваженнями, поточним статусом активності акаунту, хеш пароля та логін,
 * що використовується для ідентифікації користувача та аудиту його дій в застосунку.
 * @see UserDetails
 * @see Actor
 */
@Getter @AllArgsConstructor
public class AccountPrincipal implements UserDetails {

    private final Integer accountId;
    private final String passwordHash;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;

    /**
     * Конструктор ініціалізації екземпляра користувача системи для Spring Security
     * @param account акаунт користувача системи
     */
    public AccountPrincipal(Account account) {
        this.accountId = account.getId();
        this.passwordHash = account.getPasswordHashed();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + account.getActor().getRole().name()));
        this.enabled = account.isActive();
    }

    /**
     * Отримання набору повноважень, які має автентифікований користувач.
     * @return набір повноважень або єдина роль, що визначає права автентифікованого користувача.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Повертає пароль, що використовується для авторизації користувача в системі.
     * @return пароль користувача
     */
    @Override
    public String getPassword() {
        return this.passwordHash;
    }

    /**
     * Повертає унікальний ідентифікатор користувача. Не може повертати значення
     * <code>null</code>.
     * @return унікальний ідентифікатор користувача (ніколи <code>null</code>)
     */
    @Override
    public String getUsername() {
        return this.accountId.toString();
    }

    /**
     * Зазначає статус користувача, де <code>true</code> означає, що користувач має активний акаунт,
     * тоді як <code>false</code> означає, що акаунт користувача наразі деактивовано.
     * @return <code>true</code> якщо акаунт користувача активний, <code>false</code> якщо деактивовано
     */
    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}
