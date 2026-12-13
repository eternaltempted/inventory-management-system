package org.ims.inventory.user.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.ims.inventory.common.enums.Role;
import org.ims.inventory.user.domain.Actor;
import org.ims.inventory.user.domain.Counterparty;

/**
 * Клас забезпечує отримання та передачу інформації між клієнтом та сервером,
 * обмежуючи доступ до чутливих даних.
 */
public class UserDTO {
        /**
         * ActorRequest використовується для створення й оновлення інформації про користувача
         * та не містить чутливих полів і забезпечує передачу необхідних даних між клієнтом та сервером.
         * @see Actor
         * @param firstName ім'я користувача
         * @param surname прізвище користувача
         * @param emailAddress електронна пошта користувача
         * @param phoneNumber номер телефону користувача
         * @param role роль на підприємстві
         */
        public record ActorRequest(
                @NotBlank(message = "Ім'я користувача обов'язкове.")
                @Size(max=60, message = "Ім'я користувача не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-ZA-zА-Яа-яІіЇїЄҐґ']+", message = "Ім'я може містити лише англійські та українські літери, та апостроф.")
                String firstName,

                @NotBlank(message = "Прізвище користувача обов'язкове.")
                @Size(max=60, message = "Прізвище користувача не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-ZA-zА-Яа-яІіЇїЄҐґ']+", message = "Прізвище може містити лише англійські та українські літери, та апостроф.")
                String surname,

                @NotBlank(message = "Пошта користувача обов'язкова.")
                @Email(message = "Формат електронної пошти неправильний.")
                @Size(max=254, message = "Електронна пошта не може перевищувати 254 символи.")
                String emailAddress,

                @NotBlank(message = "Номер телефону обов'язковий.")
                @Pattern(regexp = "\\+380\\d{9}", message = "Номер телефону не відповідає українському формату або містить більше ніж 10 символів.")
                String phoneNumber,

                Role role
        ) {}

        /**
         * ActorResponse використовується для повернення інформації про користувача
         * та не містить чутливих полів і забезпечує передачу необхідних даних між клієнтом та сервером.
         * @see Actor
         * @param id унікальний ідентифікатор користувача
         * @param firstName ім'я користувача
         * @param surname прізвище користувача
         * @param emailAddress електронна пошта користувача
         * @param phoneNumber номер телефону користувача
         * @param role роль на підприємстві
         * @param active статус акаунту в системі
         */
        public record ActorResponse(
                Integer id,
                String firstName,
                String surname,
                String emailAddress,
                String phoneNumber,
                Role role,
                boolean active
        ) {


                /**
                 * Фабричний метод, що дозволяє перетворювати користувача
                 * як відповідь на HTTP-запити для отримання відомостей про нього.
                 * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
                 * @param actor екземпляр партії товару
                 * @param active статус акаунту користувача
                 * @return сформована відповідь від сервера на HTTP-запит
                 */
                public static ActorResponse toResponse(Actor actor, boolean active) {
                        return new ActorResponse(
                                actor.getId(),
                                actor.getFirstName(),
                                actor.getSurname(),
                                actor.getEmailAddress(),
                                actor.getPhoneNumber(),
                                actor.getRole(),
                                active
                        );
                }

        }

        /**
         * AccountRequest використовується для створення акаунту користувача в системі IMS.
         * @param actor екземпляр користувача
         * @param pwd пароль
         */
        public record AccountRequest(
                @NotNull(message = "Користувач не може бути порожнім.")
                @Valid ActorRequest actor,

                @NotBlank(message = "Пароль є обов'язковим.")
                String pwd
        ){}

        /**
         * CounterpartyRequest використовується для створення й оновлення інформації про контрагента
         * та не містить чутливих полів і забезпечує передачу необхідних даних між клієнтом та сервером.
         * @see Actor
         * @param firstName ім'я контрагента
         * @param surname прізвище контрагента
         * @param companyName назва компанії
         * @param emailAddress електронна пошта контрагента
         * @param phoneNumber номер телефону контрагента
         * @param city місто контрагента
         * @param region область контрагента
         * @param district район контрагента
         * @param postalCode поштовий індекс контрагента
         * @param streetAddress адреса контрагента
         */
        public record CounterpartyRequest(
                @Size(max=60, message = "Ім'я контрагента не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ']*", message = "Ім'я може містити лише англійські та українські літери, та апостроф.")
                String firstName,

                @Size(max=60, message = "Прізвище контрагента не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ']*", message = "Прізвище може містити лише англійські та українські літери, та апостроф.")
                String surname,

                @Size(max=60, message = "Назва компанії не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ. '-]*", message = "Назва компанії може містити лише англійські та українські літери, апостроф та тире.")
                String companyName,

                @NotBlank(message = "Номер телефону обов'язковий.")
                @Pattern(regexp = "\\+380\\d{9}", message = "Номер телефону не відповідає українському формату або містить більше ніж 10 символів.")
                String phoneNumber,

                @NotBlank(message = "Електронна пошта обов'язкова.")
                @Email(message = "Формат електронної пошти неправильний.")
                @Size(max=254, message = "Електронна пошта не може перевищувати 254 символи.")
                String emailAddress,

                @NotBlank(message = "Назва міста обов'язкова.")
                @Size(max=60, message = "Назва міста не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ' -]+", message = "Назва міста може містити лише англійські та українські літери, апостроф та тире.")
                String city,

                @NotBlank(message = "Назва області обов'язкова.")
                @Size(max=60, message = "Назва області не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ' -]+", message = "Назва області може містити лише англійські та українські літери, апостроф та тире.")
                String region,

                @NotBlank(message = "Назва району обов'язкова.")
                @Size(max=60, message = "Назва району не може перевищувати 60 символів.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ' -]+", message = "Назва району може містити лише англійські та українські літери, апостроф та тире.")
                String district,

                @NotBlank(message = "Поштовий індекс обов'язковий.")
                @Size(max=5, message = "Поштовий індекс не може перевищувати 5 символів.")
                @Pattern(regexp = "[0-9]{5}", message = "Введений поштовий індекс не відповідає потрібному формату (п'ятизначне число)")
                String postalCode,

                @NotBlank(message = "Адреса контрагента обов'язкова.")
                @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄҐґ0-9., -']+", message = "Адреса контрагента може містити англійські та українські літери, цифри, апостроф, крапку та тире.")
                @Size(max=100, message = "Адреса контрагента не може перевищувати 100 символів.")
                String streetAddress
        ) {}

        /**
         * CounterpartyResponse використовується для повернення інформації про контрагента
         * і забезпечує передачу необхідних даних між клієнтом та сервером.
         * @param id унікальний ідентифікатор контрагента
         * @param firstName ім'я контрагента
         * @param surname прізвище контрагента
         * @param companyName назва компанії
         * @param emailAddress електронна пошта контрагента
         * @param phoneNumber номер телефону контрагента
         * @param city місто контрагента
         * @param region область контрагента
         * @param district район контрагента
         * @param postalCode поштовий індекс контрагента
         * @param streetAddress адреса контрагента
         */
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

                /**
                 * Фабричний метод, що дозволяє перетворювати контрагента
                 * як відповідь на HTTP-запити для отримання відомостей про нього.
                 * Метод забезпечує інкапсуляцію стану об'єкта, обмежуючи доступ до нього.
                 * @param counterparty контрагент
                 * @return сформована відповідь від сервера на HTTP-запит
                 */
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