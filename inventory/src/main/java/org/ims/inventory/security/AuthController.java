package org.ims.inventory.security;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.dto.AuthDtos.*;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccountService accountService;

    @PostMapping(
            value = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public TokenResponse authenticate(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    @PostMapping(
            value = "/register",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public ActorResponse register(
            @RequestBody @Valid AccountRequest request,
            @AuthenticationPrincipal AccountPrincipal issuer
    ) {
        ;
        return accountService.register(request, issuer);
    }
}


