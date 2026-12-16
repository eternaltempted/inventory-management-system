package org.ims.inventory.common.controller;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.common.service.VatRateService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Клас, що обробляє вхідні запити, які стосуються відсотків ПДВ.
 */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRATOR', 'ROLE_MANAGER')")
@RequiredArgsConstructor
public class VatRateController {

    private final VatRateService rateService;

    /**
     * Запит на створення відсотка ПДВ у довіднику.
     * @param rate відсоток ПДВ
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer)
     */
    @PostMapping("/rates/{rate}")
    @ResponseStatus(HttpStatus.CREATED)
    public VatRate create(
            @PathVariable BigDecimal rate
            ) {
        return rateService.create(rate);
    }

    /**
     * Запит на відображення списку відсотків ПДВ.
     * @return відповідь на надісланий HTTP-запит клієнтом залежно від результату виконання методу сервісного шару (layer)
     */
    @GetMapping("/rates")
    @ResponseStatus(HttpStatus.OK)
    public List<BigDecimal> getRates(
    ) {
        return rateService.getRates();
    }

    /**
     * Запит на видалення відсотка ПДВ з довідника.
     * @param rate відсоток ПДВ
     */
    @DeleteMapping("/rates/{rate}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable BigDecimal rate
    ) {
        rateService.delete(rate);
    }
}
