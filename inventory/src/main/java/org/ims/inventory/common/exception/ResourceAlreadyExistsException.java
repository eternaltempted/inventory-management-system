package org.ims.inventory.common.exception;

/**
 * Екземпляр класу або ресурс наразі існує залежно від переданого параметра до функції під час перевірки на унікальність.
 */
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
