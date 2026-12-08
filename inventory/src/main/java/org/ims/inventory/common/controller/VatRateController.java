package org.ims.inventory.common.controller;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.domain.VatRate;
import org.ims.inventory.common.service.VatRateService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('ADMINISTRATOR', 'MANAGER')")
@RequiredArgsConstructor
public class VatRateController {

    private final VatRateService rateService;

    @PostMapping("/rates/{rate}")
    @ResponseStatus(HttpStatus.CREATED)
    public VatRate create(
            @PathVariable BigDecimal rate
            ) {
        return rateService.create(rate);
    }

    @GetMapping("/rates")
    @ResponseStatus(HttpStatus.OK)
    public List<BigDecimal> getRates(
    ) {
        return rateService.getRates();
    }

    @DeleteMapping("/rates/{rate}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable BigDecimal rate
    ) {
        rateService.delete(rate);
    }
}
