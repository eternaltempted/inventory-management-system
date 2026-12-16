package org.ims.inventory.common.exception;

/**
 * Дата, що передається в параметрах функції не відповідає формату або не виходить за межі,
 * визначені бізнес-правилами конкретного сервісного шару.
 */
public class InvalidDateException extends RuntimeException {
    public InvalidDateException(String message) {
        super(message);
    }
}
