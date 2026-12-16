package org.ims.inventory.common.util;

import java.util.*;

/**
 * Допоміжний метод для нормалізації даних, що передаються через HTTP-запити
 */
public class FieldNormalizer {

    /**
     * Перетворює рядок у формат Sentence case.
     * @param value вхідний рядок
     * @return рядок із великої букви
     */
    public static String toSentenceCase(String value) {
        if (value == null || value.isBlank()) return null;
        return value.substring(0, 1).toUpperCase(Locale.ROOT)
                + value.substring(1).trim();
    }

    /**
     * Перетворює всі символи рядка на малі літери.
     * @param value вхідний рядок
     * @return рядок у нижньому регістрі
     */
    public static String toLowerCase(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Перетворює всі символи рядка на великі літери.
     * @param value вхідний рядок
     * @return рядок у верхньому регістрі
     */
    public static String toUpperCase(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

}
