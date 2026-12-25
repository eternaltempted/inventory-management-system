package org.ims.inventory.user.controller;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.service.CounterpartyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються
 * контрагентів та виконання операцій над їхніми записами.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
public class CounterpartyController {

    private final CounterpartyService counterpartyService;

    /**
     * Створення контрагента у довіднику.
     * @param dto екземпляр контрагента
     * @return створений запис контрагента з даними, що зберігаються у базі даних
     */
    @PostMapping("/counterparties")
    @ResponseStatus(HttpStatus.CREATED)
    public CounterpartyResponse create(
           @RequestBody @Validated CounterpartyRequest dto
    ) {
        return counterpartyService.create(dto);
    }

    /**
     * Отримання довідника з контрагентами.
     * @return записи контрагентів
     */
    @GetMapping("/counterparties")
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<CounterpartyResponse> getCounterparties(
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size=5,
                    sort="id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {
        return new PagedModel<>(counterpartyService.getAll(search, pageable));
    }

    /**
     * Отримання контрагента у довіднику за його унікальним ідентифікатором.
     * @param id унікальний ідентифікатор контрагента
     * @return запис контрагента з даними, що зберігаються у базі даних
     */
    @GetMapping("/counterparties/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CounterpartyResponse getCounterpartyById(
            @PathVariable Integer id
    ) {
        return counterpartyService.getCounterpartyById(id);
    }

    /**
     * Оновлення контрагента у довіднику.
     * @param dto екземпляр контрагента
     * @return оновлений запис контрагента з даними, що зберігаються у базі даних
     */
    @PatchMapping("/counterparties/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CounterpartyResponse updateCounterparty(
            @PathVariable Integer id,
            @Validated @RequestBody CounterpartyRequest dto
    ) {
        return counterpartyService.updateCounterparty(id, dto);
    }

    /**
     * Видалення контрагента у довіднику.
     * @param id унікальний ідентифікатор контрагента
     */
    @DeleteMapping("/counterparties/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCounterparty(
            @PathVariable Integer id
    ) {
        counterpartyService.deleteCounterparty(id);
    }
}
