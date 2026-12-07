package org.ims.inventory.receipt.outbound.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('ADMINISTRATOR', 'MANAGER')")
@RequiredArgsConstructor
public class OutboundDeliveryController {
    //todo: endpoints
}
