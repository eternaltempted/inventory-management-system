package org.ims.inventory.common.util;

import java.util.*;

public class FieldNormalizer {

    public static String toSentenceCase(String value) {
        if (value == null || value.isBlank()) return null;
        return value.substring(0, 1).toUpperCase(Locale.ROOT)
                + value.substring(1).toLowerCase(Locale.ROOT).trim();
    }

    public static String toLowerCase(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public static String toUpperCase(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

}
