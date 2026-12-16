package org.ims.inventory.user.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.enums.Role;
import org.ims.inventory.common.exception.BusinessRuleViolationException;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.domain.Account;
import org.ims.inventory.user.domain.Actor;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.ActorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;

/**
 * Клас-сервіс для керування записами акаунтів користувачів з визначеною бізнес-логікою, нормалізацією даних
 * Використовується REST-контролером <code>AccountRepository</code> для доступу до бази даних для отримання інформації
 * про акаунти користувачів з можливістю повноцінного керування записами БД.
 */
@Validated
@Service
@RequiredArgsConstructor
public class AccountService {

    private final ActorRepository actors;
    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    /**
     * Здійснює реєстрацію (додавання) акаунта користувача із зазначенням персональної інформації користувача
     * та задання пароля для входу до системи.
     * @param request запит на формування акаунту користувача (його персональні дані, роль та пароль)
     * @param principal користувач, що здійснює операцію реєстрації, лише надається доступ для <code>Role.ADMINISTRATOR</code>
     * @return персональна інформація користувача без зазначення креденціалів
     */
    @Transactional
    public ActorResponse register(AccountRequest request, AccountPrincipal principal) {

        Account user = accounts.getReferenceById(principal.getAccountId());

        ActorRequest dto = request.actor();
        String email = dto.emailAddress().trim().toLowerCase(Locale.ROOT);

        if (actors.existsByPhoneNumber(dto.phoneNumber().trim())) {
            throw new ResourceAlreadyExistsException("Користувач з вказаним номером телефону вже існує в системі.");
        }

        if (actors.existsByEmailAddress(email)) {
            throw new ResourceAlreadyExistsException("Користувач з вказаною поштою вже існує в системі.");
        }

        Actor actor = new Actor(
                dto.firstName(),
                dto.surname(),
                dto.emailAddress().toLowerCase(),
                dto.phoneNumber(),
                dto.role(),
                user
        );

        actors.save(actor);

        Account account = new Account(
                actor,
                user,
                passwordEncoder.encode(request.pwd()),
                true
        );

        accounts.save(account);

        return ActorResponse.toResponse(actor, true);
    }

    /**
     * Отримання акаунта користувача за його унікальним ідентифікатором.
     * @param id унікальний ідентифікатор акаунта користувача
     * @return персональна інформація користувача без зазначення креденціалів
     */
    @Transactional(readOnly = true)
    public ActorResponse getUserById(
            Integer id
    ) {
        return accounts.findByActor_Id(id)
                .map(account -> ActorResponse.toResponse(account.getActor(), account.isActive()))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Користувача не знайдено."
                ));
    }

    /**
     * Отримання усіх наявних акаунтів користувачів за його унікальним ідентифікатором.
     * @return персональна інформація користувачів без зазначення креденціалів
     */
    @Transactional(readOnly = true)
    public List<ActorResponse> getUsers() {
        return accounts.findAll()
                .stream().map(account -> ActorResponse.toResponse(account.getActor(), account.isActive()))
                .toList();
    }

    /**
     * Оновлення інформації про користувача системи.
     * @param id унікальний ідентифікатор акаунта користувача
     * @param dto оновлена інформація (екземпляр) користувача
     * @return персональна інформація користувача без зазначення креденціалів
     */
    @Transactional
    public ActorResponse updateUser(
            Integer id,
            ActorRequest dto
    ) {

        Account account = accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Акаунт користувача не знайдено."
                ));

        Optional.ofNullable(FieldNormalizer.toSentenceCase(dto.firstName()))
                .ifPresent(account.getActor()::setFirstName);

        Optional.ofNullable(FieldNormalizer.toSentenceCase(dto.surname()))
                .ifPresent(account.getActor()::setSurname);

        Optional.ofNullable(dto.emailAddress())
                .ifPresent(account.getActor()::setEmailAddress);

        Optional.ofNullable(dto.phoneNumber())
                .ifPresent(account.getActor()::setPhoneNumber);

        Optional.ofNullable(dto.role())
                .ifPresent(account.getActor()::setRole);

        return ActorResponse.toResponse(account.getActor(), account.isActive());
    }

    /**
     * Деактивація акаунту користувача за його унікальним ідентифікатором.
     * @param id унікальний ідентифікатор користувача
     * @return персональна інформація користувача та статус
     */
    @Transactional
    public ActorResponse deactivate(
            Integer id
    ) {
        Account account = accounts.findByActor_Id(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Акаунт користувача не знайдено."
                ));

        if (!account.isActive()) {
            throw new BusinessRuleViolationException(
                    "Акаунт користувача вже деактивовано."
            );
        }

        account.updateStatus(false);
        return ActorResponse.toResponse(account.getActor(), account.isActive());
    }

    /**
     * Активація акаунту користувача за його унікальним ідентифікатором.
     * @param id унікальний ідентифікатор користувача
     * @return персональна інформація користувача та статус
     */
    @Transactional
    public ActorResponse activate(
            Integer id
    ) {
        Account account = accounts.findByActor_Id(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Акаунт користувача не знайдено."
                ));

        if (account.isActive()) {
            throw new BusinessRuleViolationException(
                    "Акаунт користувача вже активовано."
            );
        }

        account.updateStatus(true);
        return ActorResponse.toResponse(account.getActor(), account.isActive());
    }

    /**
     * Створення первинного адміністратора система для входу в IMS
     * @return повертає пароль, якщо адміністратора не існує, або <code>null</code>, якщо існує.
     */
    @Transactional
    public List<String> createInitialAdmin() {
        if (accounts.count() > 0) {
            return null;
        }

        String emailAddress = "admin@example.com";
        String password = UUID.randomUUID().toString();

        Actor actor = new Actor(
                    "Адміністратор",
                    "Системи",
                    emailAddress,
                    "+380671234567",
                    Role.ADMINISTRATOR,
                    null
            );

            Account account = new Account(
                    actor,
                    null,
                    passwordEncoder.encode(password),
                    true
                    );

            accounts.save(account);

            return List.of(password, emailAddress);
    }
}
