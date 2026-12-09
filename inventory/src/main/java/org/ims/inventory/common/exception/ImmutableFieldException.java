package org.ims.inventory.common.exception;

/**
 * Поле/атрибут, над яким проводиться операція, неможливо змінити через його унікальність
 * або обмеження, що визначені бізнес-правилами конкретного сервісного шару.
 */
public class ImmutableFieldException extends RuntimeException {
    public ImmutableFieldException(String message) {
        super(message);
    }
}
