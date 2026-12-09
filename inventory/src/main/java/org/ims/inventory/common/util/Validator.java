package org.ims.inventory.common.util;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Клас для перевірки коректності вхідних даних
 */
public class Validator {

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
}
