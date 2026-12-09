package org.ims.inventory.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
@Slf4j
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
    public ResponseEntity<?> handleResourceNotFoundException(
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
    @ExceptionHandler(ImmutableFieldException.class)
    public ResponseEntity<?> handleImmutableFieldException(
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
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<?> handleResourceAlreadyExistsException(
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
    @ExceptionHandler(InvalidDateException.class)
    public ResponseEntity<?> handleInvalidDateException(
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
    @ExceptionHandler(ResourceInUseException.class)
    public ResponseEntity<?> handleResourceInUseException(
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
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<?> handleBusinessRuleViolationException(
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
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex
    ) {

        log.error("Database integrity violation", ex);

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", "Операцію неможливо виконати через конфлікт даних.");
        errorDetails.put("status", HttpStatus.CONFLICT);

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>InsufficientQuantityException</code>.
     * Цей метод повертає статус <code>409 Conflict</code>,
     * що вказує на те, що під час спроби перевірки кількості товарів на складі
     * та запитуваної кількості товарів, складських залишків виявилось недостатньо
     * для оформлення товару для видаткової накладної.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler(InsufficientQuantityException.class)
    public ResponseEntity<?> handleInsufficientQuantityException(
            InsufficientQuantityException ex
    ) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", ex.getMessage());
        errorDetails.put("status", HttpStatus.CONFLICT);

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    /**
     * Перехоплення винятку <code>Expection</code>.
     * Цей метод повертає статус <code>500 Internal Server Error</code>,
     * що вказує на те, що під час спроби виконання запиту відбулась помилка,
     * що пов'язана з сервером або застосунком.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилку, час та HTTP-статус
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(
            Exception ex
    ) {

        log.error("Unexpected application error", ex);

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("message", "Внутрішня помилка сервера.");
        errorDetails.put("status", HttpStatus.INTERNAL_SERVER_ERROR);

        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Перехоплення винятку <code>MethodArgumentNotValidException</code>.
     * Цей метод повертає список помилок, якщо валідація вхідних даних не пройшла та
     * що вказує на те, що під час спроби виконання запиту запису/оновлення/видалення запису в базі даних,
     * методу було передано некоректні вхідні дані.
     * @param ex виняток, що перехоплюється
     * @return детальна інформація про помилки вхідних даних
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(Map.of(
                "message", "Помилка валідації даних.",
                "errors", errors
        ));
    }

    /**
     * Перехоплення винятку <code>AuthorizationDeniedException</code>.
     * Цей метод повертає статус <code>403 FORBIDDEN</code>,
     * що вказує на те, що під час спроби виконання запиту відбулась помилка,
     * що пов'язана з недостатніми правами користувача, який здійснює операції на сервері.
     * @param ex виняток, що перехоплюється
     * @return повідомлення про неможливість здійснення операції
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<String> handleAuthorizationDenied(
            AuthorizationDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Недостатньо прав для виконання цієї операції.");
    }
}
