package org.ims.inventory.user.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.enums.Role;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра користувача з його особистими даними та контактною інформацією.
 * Клас може створювати як і користувачів системи, так і окремі сутності, наприклад, комірників, які не мають доступу до системи.
 * Встановлюється роль для визначення її прав на підприємстві.
 */
@Entity
@Table(name = "actor")
@Getter @Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Integer id;

    @Size(max = 60)
    @NotNull
    @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ']+")
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Size(max = 60)
    @NotNull
    @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ']+")
    @Column(name = "surname", nullable = false, length = 60)
    private String surname;

    @Size(max = 254)
    @NotNull @Email
    @Column(name = "email_address", nullable = false, unique = true, length = 254)
    private String emailAddress;

    @Size(max = 20)
    @NotNull @Pattern(regexp = "\\+380\\d{9}")
    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    private Role role;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    @Setter(AccessLevel.NONE)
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
     * Встановлює користувача системи, що створює запис про користувача та час створення на поточний (з урахуванням часового поясу).
     * @param user користувач системи, що створює запис про користувача. Використання параметра null забороняється.
     */
    private void setUserOnCreate(Account user) {
        this.createdBy = Objects.requireNonNull(user);
        this.createdAt = OffsetDateTime.now();
    }
}
