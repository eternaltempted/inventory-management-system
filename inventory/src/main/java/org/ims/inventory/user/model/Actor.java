package org.ims.inventory.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.user.Role;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра користувача з його особистими даними та контактною інформацією.
 * Клас може створювати як і користувачів системи, так і окремі сутності, наприклад, комірників, які не мають доступу до системи.
 * Встановлюється роль для визначення її прав на підприємстві.
 */
@Entity
@Table(name = "actor")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    @Size(max = 60)
    @NotNull
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Size(max = 60)
    @NotNull
    @Column(name = "surname", nullable = false, length = 60)
    private String surname;

    @Size(max = 254)
    @NotNull
    @Column(name = "email_address", nullable = false, unique = true, length = 254)
    private String emailAddress;

    @Size(max = 20)
    @NotNull
    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    private Role role;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private Account createdBy;

    /**
     * Конструктор ініціалізації користувача із зазначенням параметрів, необхідних для його реєстрації в системі.
     * @param firstName ім'я користувача
     * @param surname прізвище користувача
     * @param emailAddress електронна пошта користувача
     * @param phoneNumber номер телефону користувача
     */
    public Actor(
            String firstName,
            String surname,
            String emailAddress,
            String phoneNumber,
            Role role,
            Account issuer
    ) {
        this.firstName = firstName;
        this.surname = surname;
        this.emailAddress = emailAddress;
        this.phoneNumber = phoneNumber;
        this.role = role;

        setUserOnCreate(issuer);
    }

    /**
     * Встановлює роль для користувача системи.
     * @param role роль, яка встановлюється користувачу <code>customer</code>
     */
    public void updateRole(Role role) {
        this.role = role;
    }

    private void updateActorName(String firstName, String surname) {
        this.firstName = firstName;
        this.surname = surname;
    }

    /**
     * Метод для встановлення номера телефону користувача.
     * @param phoneNumber новий номер телефона користувача
     */
    private void updatePhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Метод для встановлення електронної пошти користувача.
     * @param emailAddress нова електронна адреса користувача
     */
    private void updateEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    /**
     * Встановлює користувача системи, що створює запис про користувача та час створення на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює запис про користувача. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }
}
