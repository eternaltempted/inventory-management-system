package org.ims.inventory.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.util.Validator;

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
        updateActorDetails(firstName, surname, emailAddress, phoneNumber);
        setUserOnCreate(issuer);
        updateRole(issuer, role);
    }

    /**
     * Метод для оновлення даних користувача з перевіркою на null, порожні значення та відповідність конкретним форматам.
     * @param firstName ім'я користувача
     * @param surname прізвище користувача
     * @param emailAddress електронна пошта користувача
     * @param phoneNumber номер телефону користувача
     */
    private void updateActorDetails(
            String firstName,
            String surname,
            String emailAddress,
            String phoneNumber
    ) {
        updateActorName(firstName, surname);
        updatePhoneNumber(phoneNumber);
        updateEmailAddress(emailAddress);
    }

    /**
     * Встановлює роль для користувача системи.
     * @param issuer користувач, який встановлює роль
     * @param role роль, яка встановлюється користувачу <code>customer</code>
     */
    public void updateRole(Account issuer, Role role) {
        Validator.validateObject(role, "Роль");
        Validator.validateObject(issuer, "Ініціатор");


        if (issuer.getActor().getRole() != Role.ADMINISTRATOR) {
            throw new SecurityException(
                    "Помилка: Недостатньо прав для виконання цієї операції."
            );
        }

        if (this.id != null && issuer.getActor().getId().equals(this.getId())) {
            throw new IllegalStateException(
                    "Помилка: Неможливо змінити роль користувача."
            );
        }

        this.role = role;
    }

    private void updateActorName(String firstName, String surname) {
        Validator.validateString(firstName, "Ім'я");
        Validator.validateString(surname, "Прізвище");

        this.firstName = firstName;
        this.surname = surname;
    }

    /**
     * Метод для встановлення номера телефону користувача.
     * @param phoneNumber новий номер телефона користувача
     */
    private void updatePhoneNumber(String phoneNumber) {
        if (!Validator.isValidPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "Помилка: Номер телефону не відповідає допустимому формату."
            );
        }

        this.phoneNumber = phoneNumber;
    }

    /**
     * Метод для встановлення електронної пошти користувача.
     * @param emailAddress нова електронна адреса користувача
     */
    private void updateEmailAddress(String emailAddress) {
        if (!Validator.isValidEmailAddress(emailAddress)) {
            throw new IllegalArgumentException(
                    "Помилка: Електронна пошта не відповідає допустимому формату."
            );
        }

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
