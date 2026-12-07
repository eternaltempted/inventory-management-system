package org.ims.inventory.stock.controller;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository inventoryRepository;

}
