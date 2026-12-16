package org.ims.inventory.common.exception;

/**
 * Виняток про відсутність конкретного екземпляра/сутності у базі даних.
 */
public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
