package org.ims.inventory.util;

import org.ims.inventory.domain.Role;
import org.ims.inventory.domain.WarehouseActor;

import java.util.Objects;

/**
 * Клас для перевірки коректності вхідних даних
 */
public class Validator {

    /**
     * Метод для перевірки валідності номера телефона користувачем.
     * @param phoneNumber номер телефона екземпляра
     * @return <code>true</code> у разі, якщо номер телефону є валідним або <code>false</code>, якщо номер телефону містить некоректне значення.
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        Objects.requireNonNull(phoneNumber, "Помилка: Номер телефону користувача не може бути null.");

        if (phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Помилка: Номер телефону користувача не може бути порожнім.");
        }

        if (!phoneNumber.matches("^\\+380\\d{9}$")) {
            throw new IllegalArgumentException("Помилка: Введений номер не відповідає допустимому формату.");
        }

        return true;
    }

    /**
     * Метод для перевірки валідності електронної пошти.
     * @param email електронна пошта екземпляра
     * @return <code>true</code> у разі, якщо пошта є валідною або <code>false</code>, якщо пошта містить некоректне значення.
     */
    public static boolean isValidEmailAddress(String email) {
        Objects.requireNonNull(email, "Помилка: Електронна пошта користувача не може бути null.");

        if (email.isBlank()) {
            throw new IllegalArgumentException("Помилка: Електронна пошта користувача не може бути порожньою.");
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Помилка: Електронна пошта користувача не відповідає допустимому формату.");
        }

        return true;
    }

    /**
     * Метод для перевірки валідності конкретного текстового поля.
     * @param value вхідне значення текстового поля
     * @param fieldName назва поля, що перевіряється
     */
    public static void validateString(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Помилка: " + fieldName + " не може бути порожнім або null.");
        }
    }

    /**
     * Метод для перевірки валідності конкретного поля будь-якого екземпляра.
     * @param value вхідне значення поля
     * @param fieldName назва поля, що перевіряється
     */
    public static void validateObject(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Помилка: " + fieldName + " не може бути null.");
        }
    }

    /**
     * Метод для перевірки користувача системи на наявність конкретної ролі.
     * @param actor користувач системи, що перевіряється на наявність ролі
     * @param requiredRole роль, яку повинен мати користувач
     * @return <code>true</code> у разі, якщо користувач системи має цю роль, інакше - <code>false</code>.
     */
    public static boolean hasRole(WarehouseActor actor, Role requiredRole) {
        return actor.getRole() == requiredRole;
    }

}
