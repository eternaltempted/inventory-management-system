package org.ims.inventory.security;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.dto.AuthDtos.*;
import org.ims.inventory.user.dto.UserDTO;
import org.ims.inventory.user.model.Account;
import org.ims.inventory.user.service.AccountService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
    public TokenResponse authenticate(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping(
            value = "/register",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> register(
            @RequestBody UserDTO.AccountRequest request,
            @RequestBody Account issuer
    ) {
        accountService.register(request, issuer);
        return ResponseEntity.ok().build();
    }
}


