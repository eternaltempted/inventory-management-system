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

/**
 * Клас, що обробляє вхідні запити, які стосуються
 * користувачів системи та виконання операцій над їхніми записами.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * Запит на реєстрацію користувача в системі IMS
     * @param request екземпляр користувача
     * @param issuer користувач, що виконує операцію реєстрації
     * @return екземпляр користувача з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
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

    /**
     * Запит на деактивацію акаунта користувача в системі IMS
     * @param id унікальний ідентифікатор акаунта користувача
     * @return екземпляр користувача з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    @PatchMapping("/users/{id}/deactivate")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse deactivate(
            @PathVariable Integer id
    ) {
        return accountService.deactivate(id);
    }

    /**
     * Запит на активацію акаунта користувача в системі IMS
     * @param id унікальний ідентифікатор акаунта користувача
     * @return екземпляр користувача з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    @PatchMapping("/users/{id}/activate")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse activate(
            @PathVariable Integer id
    ) {
        return accountService.activate(id);
    }

    /**
     * Запит на отримання акаунта користувача в системі IMS
     * @param id унікальний ідентифікатор акаунта користувача
     * @return екземпляр користувача з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER', 'ROLE_COURIER')")
    @GetMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse getUserById(
            @PathVariable Integer id
    ) {
        return accountService.getUserById(id);
    }

    /**
     * Запит на отримання акаунтів користувачів в системі IMS
     * @return список користувачів з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    public List<UserDTO.ActorResponse> getUsers() {
        return accountService.getUsers();
    }

    /**
     * Запит на оновлення інформації акаунта користувача в системі IMS
     * @param id унікальний ідентифікатор акаунта користувача
     * @param dto оновлений екземпляр користувача
     * @return оновлений екземпляр користувача з даними, що зберігаються в базі даних
     */
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    @PatchMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO.ActorResponse updateUser(
            @PathVariable Integer id,
            @RequestBody @Valid UserDTO.ActorRequest dto
    ) {
        return accountService.updateUser(id, dto);
    }


}
