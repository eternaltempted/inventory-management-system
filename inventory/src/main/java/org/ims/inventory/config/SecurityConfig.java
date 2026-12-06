package org.ims.inventory.config;

import jakarta.servlet.DispatcherType;
import org.ims.inventory.security.service.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Клас для керування безпековими налаштуваннями вебзастосунку та фільтрами безпеки.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Налаштовує ланцюжок фільтрів безпеки HTTP для застосунку.
     * <p>
     * Конфігурація орієнтована на REST API з автентифікацією через JWT (JSON Web Token) без сесій.
     * Відкриті лише шляхи входу та обробки помилок, усі інші запити вимагають автентифікації.
     *
     * @param http HTTP-об'єкт конфігурації безпеки запитів
     * @param jwtFilter клас фільтра, який гарантує одне виконання на кожне відправлення запиту
     * @return ланцюжок фільтрів безпеки
     * @throws Exception якщо конфігурацію не вдалося побудувати
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter)
            throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login").permitAll()
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * Створює кодувальник паролів на основі BCrypt для хешування
     * та перевірки паролів користувачів.
     * @return кодувальник паролів BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
