package org.ims.inventory.security.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.security.dto.AuthDtos.*;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.repository.AccountRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Клас, відповідальний за реалізацію бізнес-логіки автентифікації.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Здійснення операції входу користувача в акаунт системи IMS з генеруванням токена,
     * перевіркою правильності креденціалів.
     * @param request запит на вхід користувача (пошта та пароль)
     * @return згенерований JWT токен
     */
    public TokenResponse login(LoginRequest request) {
        Account account = accounts.findAccountByEmailAddress(request.email())
                .filter(Account::isActive)
                .filter(a -> passwordEncoder.matches(request.password(), a.getPasswordHashed()))
                .orElseThrow(() -> new BadCredentialsException("Неправильний логін або пароль."));
        String jwtToken = jwtService.generateToken(new AccountPrincipal(account));
        return new TokenResponse(jwtToken, "Bearer", jwtService.getExpirationTime().toMinutes());
    }

}
