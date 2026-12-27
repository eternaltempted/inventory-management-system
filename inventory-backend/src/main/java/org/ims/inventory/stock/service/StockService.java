package org.ims.inventory.stock.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.stock.dto.InventoryDTO.*;
import org.ims.inventory.stock.repository.InventoryRepository;
import org.ims.inventory.stock.repository.ProductBatchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Клас-сервіс для керування інвентаризаційними записами та залишками підприємства.
 * Використовується REST-контролером <code>StockController</code> для доступу до бази даних для отримання інформації
 * з попередньою реалізацією бізнес-логіки у сервісному шарі застосунку.
 */
@Service
@RequiredArgsConstructor
public class StockService {

    private final InventoryRepository inventory;
    private final ProductBatchRepository batches;

    /**
     * Отримання усіх інвентаризаційних записів (залишків складського підприємства).
     * @return інвентаризаційні записи
     */
    @Transactional(readOnly = true)
    public Page<InventoryResponse> findAll(String search, Pageable pageable) {
        return inventory.findBySearch(search, pageable)
                .map(InventoryResponse::toResponse);
    }

    /**
     * Отримання інвентаризаційного запису (партії) за конкретним товаром
     * @param productId ідентифікатор товарної позиції
     * @return список партій, що закріплені за товаром
     */
    @Transactional(readOnly = true)
    public List<BatchResponse> findByProduct(Long productId) {
        return batches.findAllByProduct_IdOrderByExpiryDateAsc(productId)
                .stream().map(BatchResponse::toResponse).toList();
    }

    @Deprecated
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryList() {
        return inventory.findAllWithBatchAndProduct().stream().map(
                InventoryResponse::toResponse
        ).toList();
    }
}
