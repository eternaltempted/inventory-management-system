package org.ims.inventory.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.ims.inventory.user.domain.Account;

/**
 * Централізований доступ до класів, відповідальних за передачу персональних даних користувача
 * між клієнтом та сервером та поверненням токена JWT.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuthDtos {

    /**
     * <b>LoginRequest</b> використовується для передачі персональних даних користувача між клієнтом та сервером,
     * при цьому забороняючи зміну полів екземпляра класу, що визначаються бізнес-правилами застосунку.
     * @see Account
     * @param email електронна пошта користувача
     * @param password пароль користувача у відкритому вигляді, що використовується для створення облікового запису
     */
    public record LoginRequest(
            @NotBlank(message = "Електронна пошта обов'язкова.")
            @Email(message = "Формат електронної пошти неправильний.")
            String email,

            @NotBlank (message = "Пароль обов'язковий")
            String password
    ) {}

    /**
     * Клас використовується для повернення токена JWT у результаті успішної автентифікації клієнта через <code>AuthController</code>.
     * JWT містить наступні компоненти:
     * <ul>
     *    <li>Header - тип токена та алгоритм</li>
     *    <li>Payload - дані користувача та повноваження</li>
     *    <li>Signature - забезпечує токен від можливих підробок</li>
     * </ul>
     * @param accessToken токен JWT
     * @param tokenType тип токена (наприклад, <code>Bearer</code>)
     * @param expiresIn термін дії токена (в секундах)
     */
    public record TokenResponse(
            String accessToken,
            String tokenType,
            long expiresIn
    ) {
    }
}
