package org.ims.inventory.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.util.Validator;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземплярів користувачів підприємства для доступу до вебзастосунку
 */
@Entity
@Table(name = "account")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", unique = true, nullable = false)
    private Actor actor;

    @NotBlank
    @Column(name = "password_hashed", nullable = false)
    private String passwordHashed;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private Account createdBy;

    /**
     * Конструктор ініціалізації екземпляра користувача в ІС для отримання доступу до вебзастосунку та можливості здійснення складських операцій.
     * @param customer користувач, реєстрація якого відбувається в ІС
     * @param issuer користувач системи, що ініціює реєстрації особи в ІС
     * @param password пароль в хешованому вигляді
     * @param isActive статус користувача
     */
    public Account(Actor customer, Account issuer, String password, boolean isActive) {
        Validator.validateObject(customer, "Користувач системи");
        Validator.validateObject(issuer, "Ініціатор");
        Validator.validateString(password, "Пароль");

        setActorOnCreate(issuer);

        this.actor = customer;
        this.passwordHashed = password;

        updateStatus(isActive);
    }

    /**
     * Метод для встановлення статусу користувача.
     * @param isActive новий статус користувача
     */
    private void updateStatus(boolean isActive) {
        this.isActive = isActive;
    }


    /**
     * Встановлює користувача системи, що створює запис про користувача складу та час формування запису на поточний (з урахування часового поясу).
     * @param actor користувач системи, що створює запис. Використання параметра null забороняється.
     */
    private void setActorOnCreate(Account actor) {
        this.createdBy = Objects.requireNonNull(actor);
        this.createdAt = OffsetDateTime.now();
    }
}
