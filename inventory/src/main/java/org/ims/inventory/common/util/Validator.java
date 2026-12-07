package org.ims.inventory.common.util;

import org.ims.inventory.user.domain.Actor;
import org.ims.inventory.common.enums.Role;

import java.math.BigDecimal;
import java.math.BigInteger;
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
        Objects.requireNonNull(phoneNumber, "Номер телефону користувача не може бути null.");

        if (phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Номер телефону користувача не може бути порожнім.");
        }

        if (!phoneNumber.matches("^\\+380\\d{9}$")) {
            throw new IllegalArgumentException("Введений номер не відповідає допустимому формату.");
        }

        return true;
    }

    /**
     * Метод для перевірки валідності електронної пошти.
     * @param email електронна пошта екземпляра
     * @return <code>true</code> у разі, якщо пошта є валідною або <code>false</code>, якщо пошта містить некоректне значення.
     */
    public static boolean isValidEmailAddress(String email) {
        Objects.requireNonNull(email, "Електронна пошта користувача не може бути null.");

        if (email.isBlank()) {
            throw new IllegalArgumentException("Електронна пошта користувача не може бути порожньою.");
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Електронна пошта користувача не відповідає допустимому формату.");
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
            throw new IllegalArgumentException(fieldName + " не може бути порожнім або null.");
        }
    }

    /**
     * Метод для перевірки валідності конкретного поля будь-якого екземпляра.
     * @param value вхідне значення поля
     * @param fieldName назва поля, що перевіряється
     */
    public static void validateObject(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " не може бути null.");
        }
    }

    /**
     * Метод для перевірки користувача системи на наявність конкретної ролі.
     * @param actor користувач системи, що перевіряється на наявність ролі
     * @param requiredRole роль, яку повинен мати користувач
     * @return <code>true</code> у разі, якщо користувач системи має цю роль, інакше - <code>false</code>.
     */
    public static boolean hasRole(Actor actor, Role requiredRole) {
        return actor.getRole() == requiredRole;
    }

    /**
     * Метод для перевірки коректності введення вхідної ціни товару/продукту.
     * @param amount вхідне значення поля ціни
     */
    public static void validateNumber(Number amount) {
        if (amount == null) throw new IllegalArgumentException("Число не може бути null.");
        switch (amount) {
            case BigDecimal bd -> {
                if (bd.signum() < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Integer i -> {
                if (i < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Float f -> {
                if (f.isInfinite() || f.isNaN() || f < 0.0f) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case BigInteger bi -> {
                if (bi.signum() < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Double d -> {
                if (d.isInfinite() || d.isNaN() || d < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Long l -> {
                if (l < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Short s -> {
                if (s < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            case Byte b -> {
                if (b < 0) {
                    throw new IllegalArgumentException("Число не може бути нижчим за нуль.");
                }
            }
            default -> throw new IllegalArgumentException("Переданий аргумент не є числом.");
            
        }
    }

    /**
     * Метод для перевірки відхилення між прийнятим товаром підприємством та фактичною кількістю доставленого товару контрагентом.
     * @param qtyAccepted кількість прийнятого товару
     * @param qtyDelivered кількість доставленого товару
     * @return <code>true</code> у разі, якщо відхилення справді є, інакше - <code>false</code>.
     */
    public static boolean hasDeviation(BigDecimal qtyAccepted, BigDecimal qtyDelivered) {
        if (qtyAccepted == null || qtyAccepted.signum() < 0 && qtyDelivered == null || qtyDelivered.signum() < 0) {
            throw new IllegalArgumentException("Кількість не може бути нижчою за нуль або null.");
        }

        return qtyAccepted.subtract(qtyDelivered).signum() < 0;
    }
}
