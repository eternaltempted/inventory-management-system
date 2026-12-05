package org.ims.inventory.user.controller;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.service.CounterpartyService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class CounterpartyController {

    private final CounterpartyService counterpartyService;

    @PostMapping("/counterparties")
    @ResponseStatus(HttpStatus.CREATED)
    public CounterpartyResponse create(
           @RequestBody @Validated CounterpartyRequest dto
    ) {
        return counterpartyService.create(dto);
    }

    @GetMapping("/counterparties")
    @ResponseStatus(HttpStatus.OK)
    public List<CounterpartyResponse> getCounterparties() {
        return counterpartyService.getCounterparties();
    }

    @GetMapping("/counterparties/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CounterpartyResponse getCounterpartyById(
            @PathVariable Integer id
    ) {
        return counterpartyService.getCounterpartyById(id);
    }

    @PatchMapping("/counterparties/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CounterpartyResponse updateCounterparty(
            @PathVariable Integer id,
            @Validated @RequestBody CounterpartyRequest dto
    ) {
        return counterpartyService.updateCounterparty(id, dto);
    }

    @DeleteMapping("/counterparties/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCounterparty(
            @PathVariable Integer id
    ) {
        counterpartyService.deleteCounterparty(id);
    }
}
