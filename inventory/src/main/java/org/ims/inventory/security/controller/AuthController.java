package org.ims.inventory.security.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.service.AuthService;
import org.ims.inventory.security.dto.AuthDtos.*;
import org.ims.inventory.user.dto.UserDTO.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Клас, що обробляє вхідні запити, які стосуються авторизації користувачів в IMS
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Надає endpoint на вхід користувачам до системи IMS з перевіркою в сервісному шарі на правильність credentials тощо.
     * @param request запит користувача, що містить електронну пошту та пароль для автентифікації користувача через сервісний шар застосунку
     * @return сформований токен та термін дії токена
     */
    @PostMapping(
            value = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public TokenResponse authenticate(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }
}


