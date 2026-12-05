package org.ims.inventory.user.dto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.user.Role;
import org.ims.inventory.user.model.Actor;
import org.ims.inventory.user.model.Counterparty;

public class UserDTO {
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
        public record ActorRequest(
                @NotBlank @Size(max=60) String firstName,
                @NotBlank @Size(max=60) String surname,
                @NotBlank @Email @Size(max=254) String emailAddress,
                @NotBlank @Pattern(regexp = "\\+380\\d{9}") String phoneNumber,
                @NotNull Role role
        ) {}

        public record ActorResponse(
                Integer id,
                String firstName,
                String surname,
                String emailAddress,
                String phoneNumber,
                Role role,
                boolean isActive
        ) {

                public static ActorResponse toResponse(Actor actor) {
                        return new ActorResponse(
                                actor.getId(),
                                actor.getFirstName(),
                                actor.getSurname(),
                                actor.getEmailAddress(),
                                actor.getPhoneNumber(),
                                actor.getRole(),
                                true
                        );
                }

        }

        public record AccountRequest(
                @NotNull @Valid ActorRequest actor,
                @NotBlank String pwd
        ){}

        public record CounterpartyRequest(
                @Size(max=60) String firstName,
                @Size(max=60) String surname,
                @Size(max=60) String companyName,
                @NotBlank @Pattern(regexp = "\\+380\\d{9}") String phoneNumber,
                @NotBlank @Email @Size(max=254) String emailAddress,
                @NotBlank @Size(max=60) String city,
                @NotBlank @Size(max=60) String region,
                @NotBlank @Size(max=60) String district,
                @NotBlank @Size(max=5) String postalCode,
                @NotBlank @Size(max=100) String streetAddress
        ) {}

        public record CounterpartyResponse(
                Integer id,
                String firstName,
                String surname,
                String companyName,
                String phoneNumber,
                String emailAddress,
                String city,
                String region,
                String district,
                String postalCode,
                String streetAddress
        ) {

                public static CounterpartyResponse toResponse(Counterparty counterparty) {
                        return new CounterpartyResponse(
                                counterparty.getId(),
                                counterparty.getFirstName(),
                                counterparty.getSurname(),
                                counterparty.getCompanyName(),
                                counterparty.getPhoneNumber(),
                                counterparty.getEmailAddress(),
                                counterparty.getCity(),
                                counterparty.getRegion(),
                                counterparty.getDistrict(),
                                counterparty.getPostalCode(),
                                counterparty.getStreetAddress()
                        );
                }
        }
}


