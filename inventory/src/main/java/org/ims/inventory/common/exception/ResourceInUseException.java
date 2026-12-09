package org.ims.inventory.common.exception;

/**
 * Заборона виконання операцій над екземпляром/сутністю через його використання іншими сутностями.
 */
public class ResourceInUseException extends RuntimeException {
    public ResourceInUseException(String message) {
        super(message);
    }
}
