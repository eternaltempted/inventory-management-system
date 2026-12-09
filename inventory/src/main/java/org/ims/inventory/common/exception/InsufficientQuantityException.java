package org.ims.inventory.common.exception;

/**
 * Виняток про недостатню кількість товарів на складі
 * для формування видаткової накладної.
 */
public class InsufficientQuantityException extends RuntimeException {
    public InsufficientQuantityException(String message) {
        super(message);
    }
}
