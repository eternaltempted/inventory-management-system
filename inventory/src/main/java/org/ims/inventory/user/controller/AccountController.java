package org.ims.inventory.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ims.inventory.security.AccountPrincipal;
import org.ims.inventory.user.dto.UserDTO;
import org.ims.inventory.user.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
public class AccountController {

    private final AccountService accountService;

    @PostMapping(
            value = "/users",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO.ActorResponse registerUser(
            @RequestBody @Valid UserDTO.AccountRequest request,
            @AuthenticationPrincipal AccountPrincipal issuer
    ) {
        return accountService.register(request, issuer);
    }

    @PatchMapping("/users/{id}/deactivate")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse deactivate(
            @PathVariable Integer id
    ) {
        return accountService.deactivate(id);
    }

    @PatchMapping("/users/{id}/activate")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse activate(
            @PathVariable Integer id
    ) {
        return accountService.activate(id);
    }

    @GetMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse getUserById(
            @PathVariable Integer id
    ) {
        return accountService.getUserById(id);
    }

    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    public List<UserDTO.ActorResponse> getUsers() {
        return accountService.getUsers();
    }

    @PatchMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse updateUser(
            @PathVariable Integer id,
            @RequestBody UserDTO.ActorRequest dto
    ) {
        return accountService.updateUser(id, dto);
    }


}
