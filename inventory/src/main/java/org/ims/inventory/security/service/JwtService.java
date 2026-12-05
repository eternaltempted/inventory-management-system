package org.ims.inventory.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.security.service.JwtService.JwtConfig.JwtProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Клас-сервіс для генерації токена JWT (JSON Web Token)
 */
@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey KEY;
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties properties, JwtProperties jwtProperties) {
        this.properties = properties;
        KEY = encryptSecretKey(properties.secret);
        this.jwtProperties = jwtProperties;
    }

    /**
     * Метод для генерації JWT-токена користувачу залежно від параметра (<code>AccountPrincipal</code>), на базі якого формується токен.
     * Корисні дані, що заповнюються на етапі генерації токена:
     * <ul>
     *     <li>
     *         <code>sub</code>, що містить ідентифікатор суб'єкта, від імені якого виданий токен.
     *     </li>
     *     <li>
     *         <code>iat</code>, що містить інформацію про дату генерації токена.
     *     </li>
     *     <li>
     *         <code>exp</code>, що містить час завершення терміну дії токена.
     *     </li>
     *     <li>
     *         <code>role</code>, що містить повноваження суб'єкта.
     *     </li>
     * </ul>
     *
     * @param principal суб'єкт, на якому генерується
     * @return згенерований JWT-токен
     */
    public String generateToken(AccountPrincipal principal) {
        return Jwts.builder()
                .subject(principal.getAccountId().toString())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(properties.expiration)))
                .claim("role", principal.getAuthorities().iterator().next().getAuthority())
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Метод для отримання набору даних, що міститься всередині закодованого Base64URL.
     * @param token JWT-токен
     * @return корисні дані, що містить інформацію, яка допомагає ідентифікувати користувача
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Метод для формування секретного ключа на основі алгоритму <code>HMAC SHA-256</code>.
     * @return сформований секретний ключ, готовий для підпису та генерації токена.
     */
    private SecretKey encryptSecretKey(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public Duration getExpirationSeconds() {
        return jwtProperties.expiration;
    }

    /**
     * Клас реєстрації конфігурації на основі <code>JwtProperies.class</code>,
     * де безпосередньо формується запис з вказанням префіксу <code>security.jwt</code>, що використовується в
     * файлі конфігурації Spring Boot <code>application.properties</code>
     * @see JwtProperties
     */
    @Configuration
    @EnableConfigurationProperties(JwtProperties.class)
    static class JwtConfig {

        /**
         * Клас для створення параметрів конфігурації формування JWT-токена.
         * @param secret секретний ключ, що використовується для криптографічного підпису та перевірки JWT (HS256).
         * @param expiration час завершення терміну дії токена.
         */
        @ConfigurationProperties(prefix = "security.jwt")
        public record JwtProperties(
                String secret,
                Duration expiration
        ) {}
    }



}
