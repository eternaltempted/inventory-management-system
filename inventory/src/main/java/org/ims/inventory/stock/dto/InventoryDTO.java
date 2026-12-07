package org.ims.inventory.stock.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InventoryDTO {

    public record InventoryResponse(
            Long batchId,
            Long productId,
            Long productName,
            Long batchNumber,
            BigDecimal qty,
            String unitMeasureSymbol,
            LocalDate expiryDate
    ) {

    }

}
