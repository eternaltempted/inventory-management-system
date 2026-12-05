package org.ims.inventory.user.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.dto.UserDTO;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.user.model.Actor;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.ActorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;

@Validated
@Service
@RequiredArgsConstructor
public class AccountService {

    private final ActorRepository actorRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDTO.ActorResponse register(UserDTO.AccountRequest request, AccountPrincipal principal) {

        Account user = accountRepository.getReferenceById(principal.getAccountId());

        UserDTO.ActorRequest dto = request.actor();
        String email = dto.emailAddress().trim().toLowerCase(Locale.ROOT);


        if (actorRepository.existsByEmailAddress(email)) {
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

        actorRepository.save(actor);

        Account account = new Account(
                actor,
                user,
                passwordEncoder.encode(request.pwd()),
                true
        );

        accountRepository.save(account);

        return UserDTO.ActorResponse.toResponse(actor);
    }
}
