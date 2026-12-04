package org.ims.inventory.user.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.dto.AuthDtos;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.user.model.Actor;
import org.ims.inventory.user.model.ActorDTO;
import org.ims.inventory.user.repository.AccountRepository;
import org.ims.inventory.user.repository.ActorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class AccountService {

    private final ActorRepository actorRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(ActorDTO customer, String pwd, Account issuer) {
        Actor actor = new Actor(
                customer.firstName(),
                customer.surname(),
                customer.emailAddress().toLowerCase(),
                customer.phoneNumber(),
                customer.role(),
                issuer
        );

        actorRepository.save(actor);

        AuthDtos.LoginRequest userRequest = new AuthDtos.LoginRequest(
                customer.emailAddress(),
                passwordEncoder.encode(pwd)
        );

        accountRepository.save(
                new Account(
                        actor,
                        issuer,
                        userRequest.password(),
                        true
                )
        );
    }
}
