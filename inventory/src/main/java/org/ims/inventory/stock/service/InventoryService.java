package org.ims.inventory.stock.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
}
