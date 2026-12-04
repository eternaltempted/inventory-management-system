package org.ims.inventory.user;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.dto.user.CreateUserRequest;
import org.ims.inventory.repository.AccountRepository;
import org.ims.inventory.repository.ActorRepository;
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

        CreateUserRequest userRequest = new CreateUserRequest(
                customer,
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
