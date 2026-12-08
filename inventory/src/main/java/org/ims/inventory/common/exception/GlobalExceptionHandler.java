package org.ims.inventory.common.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Клас, відповідальний за перехоплення винятків під час обробки HTTP-запитів сервером, що були надіслані клієнтом
 * та централізоване перетворення винятків на HTTP-відповіді.
 *
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Перехоплення винятку <code>ResourceNotFoundException</code>.
     * Цей метод повертає статус <code>404 Not Found</code> та вказує на те,
     * що сервер не може знайти запитаний ресурс (наприклад,
     * якщо під час обробки запиту сервером не вдалося знайти запис в базі даних)
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     * */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.NOT_FOUND.value());

        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
    }

    /**
     * Перехоплення винятку <code>ImmutableFieldException</code>.
     * Цей метод повертає статус <code>409 Conflict</code> та вказує на те,
     * що сервер забороняє виконувати запит через невідповідність вхідних даних стандартам,
     * які визначені системою (наприклад, унікальність атрибута конкретного об'єкта, дублікати тощо).
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleImmutableFieldException(
            ImmutableFieldException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT.value());

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>ResourceAlreadyExistsException</code>.
     * Цей метод повертає статус <code>409 Conflict</code>,
     * що вказує на те, що операція конфліктує з поточним станом об'єкта
     * та клієнт намагається його змінити.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleResourceAlreadyExistsException(
            ResourceAlreadyExistsException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT.value());

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>InvalidDateException</code>.
     * Цей метод повертає статус <code>400 Bad Request</code>,
     * що вказує на те, що дата, яка передається в HTTP-запиті не відповідає
     * бізнес-правилам, визначені системою.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleInvalidDateException(
            InvalidDateException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.BAD_REQUEST);

        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    /**
     * Перехоплення винятку <code>ResourceInUseException</code>.
     * Цей метод повертає статус <code>409 Conflict</code>,
     * що вказує на те, що ресурс, над яким виконується запит, наразі використовується
     * і стан об'єкта не може бути модифіковано.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleResourceInUseException(
            ResourceInUseException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT);

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>BusinessRuleViolationException</code>.
     * Цей метод повертає статус <code>409 Conflict</code>,
     * що вказує на те, що стан об'єкта або вхідні дані, що передаються в методі порушують цілісність даних
     * та можуть негативно вплинути на його стан та інформацію, що зберігається ним.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleBusinessRuleViolationException(
            BusinessRuleViolationException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT);

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>DataIntegrityViolationException</code>.
     * Цей метод повертає статус <code>409 Conflict</code>,
     * що вказує на те, що під час спроби виконати SQL-запит,
     * якщо не вдається зіставити передані дані, зазвичай, але не виключно,
     * під час операції вставки (<code>INSERT</code>) або оновлення (<code>UPDATE</code>).
     * У результаті цього може бути порушено обмеження цілісності даних.
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT);

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }
}
