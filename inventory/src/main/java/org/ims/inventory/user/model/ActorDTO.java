package org.ims.inventory.user.model;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.user.Role;

/**
 * ActorDTO використовується для створення й оновлення інформації про користувача
 * та не містить чутливих полів і забезпечує передачу необхідних даних між клієнтом та сервером.
 * @see Actor
 * @param firstName ім'я користувача
 * @param surname прізвище користувача
 * @param emailAddress електронна пошта користувача
 * @param phoneNumber номер телефону користувача
 * @param role роль на підприємстві
 */
public record ActorDTO(
        @NotBlank @Size(max=60) String firstName,
        @NotBlank @Size(max=60) String surname,
        @NotBlank @Email @Size(max=254) String emailAddress,
        @NotBlank @Size(max=20) String phoneNumber,
        @NotNull @Enumerated(EnumType.STRING) @JdbcType(PostgreSQLEnumJdbcType.class) Role role
        ) {
}
