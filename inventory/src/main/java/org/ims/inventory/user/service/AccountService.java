package org.ims.inventory.user.service;

import lombok.RequiredArgsConstructor;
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

@Validated
@Service
@RequiredArgsConstructor
public class AccountService {

    private final ActorRepository actors;
    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ActorResponse register(AccountRequest request, AccountPrincipal principal) {

        Account user = accounts.getReferenceById(principal.getAccountId());

        ActorRequest dto = request.actor();
        String email = dto.emailAddress().trim().toLowerCase(Locale.ROOT);


        if (actors.existsByEmailAddress(email)) {
            throw new ResourceAlreadyExistsException("Користувач з цією поштою вже існує");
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

        return ActorResponse.toResponse(actor);
    }

    @Transactional(readOnly = true)
    public ActorResponse getUserById(
            Integer id
    ) {
        return actors.findById(id)
                .map(ActorResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Користувача не знайдено."
                ));
    }

    @Transactional(readOnly = true)
    public List<ActorResponse> getUsers() {
        return actors.findAll()
                .stream().map(ActorResponse::toResponse)
                .toList();
    }

    @Transactional
    public ActorResponse updateUser(
            Integer id,
            ActorRequest dto
    ) {

        Actor actor = actors.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Користувача не знайдено."
                ));

        Optional.ofNullable(FieldNormalizer.toSentenceCase(dto.firstName()))
                .ifPresent(actor::setFirstName);

        Optional.ofNullable(FieldNormalizer.toSentenceCase(dto.surname()))
                .ifPresent(actor::setSurname);

        Optional.ofNullable(dto.emailAddress())
                .ifPresent(actor::setEmailAddress);

        Optional.ofNullable(dto.phoneNumber())
                .ifPresent(actor::setPhoneNumber);

        Optional.ofNullable(dto.role())
                .ifPresent(actor::setRole);

        return ActorResponse.toResponse(actor);
    }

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
        return ActorResponse.toResponse(account.getActor());
    }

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
        return ActorResponse.toResponse(account.getActor());
    }


}
