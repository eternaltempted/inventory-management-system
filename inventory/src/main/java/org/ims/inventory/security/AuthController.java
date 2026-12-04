package org.ims.inventory.security;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.dto.AuthDtos.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public TokenResponse authenticate(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}


