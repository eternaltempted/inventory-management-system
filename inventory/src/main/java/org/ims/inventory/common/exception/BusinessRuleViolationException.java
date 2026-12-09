package org.ims.inventory.common.exception;

/**
 * Метод або операція, що виконується в сервісному шарі,
 * суворо забороняється бізнес-правилами.
 */
public class BusinessRuleViolationException extends RuntimeException {
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
