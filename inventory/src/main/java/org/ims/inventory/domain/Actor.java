package org.ims.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
import org.ims.inventory.util.Validator;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземпляра користувача з його особистими даними та контактною інформацією.
 * Клас може створювати як і користувачів системи, так і окремі сутності, наприклад, комірників, які не мають доступу до системи.
 */
@Entity
@Table(name = "actor")
@Getter @NoArgsConstructor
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
    @ColumnDefault(value = "true")
    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private WarehouseActor createdBy;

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
            WarehouseActor actor
    ) {
        updateActorDetails(firstName, surname, emailAddress, phoneNumber);
        setActorOnCreate(actor);
        updateStatus(true);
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

    private void updateActorName(String firstName, String surname) {
        Validator.validateString(firstName, "Ім'я");
        Validator.validateString(surname, "Прізвище");

        this.firstName = firstName;
        this.surname = surname;
    }

    /**
     * Метод для встановлення статусу користувача.
     * @param isActive новий статус користувача
     */
    private void updateStatus(boolean isActive) {
        if (this.isActive == isActive) {
            throw new IllegalStateException("Помилка: Статус користувача не повинен дорівнювати поточному.");
        }

        this.isActive = isActive;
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
     * @param actor користувач системи, що створює запис про користувача. Використання параметра null забороняється.
     */
    private void setActorOnCreate(WarehouseActor actor) {
        this.createdBy = Objects.requireNonNull(actor);
        this.createdAt = OffsetDateTime.now();
    }
}
