package org.ims.inventory.receipt.inbound.dto;

import jakarta.validation.constraints.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.common.enums.DocumentStatus;
import org.ims.inventory.receipt.inbound.domain.InboundReceipt;
import org.ims.inventory.receipt.inbound.domain.InboundReceiptItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class InboundReceiptDTO {

    public record InboundReceiptRequest(
            @NotBlank @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№ '-]+") @Size(max=100) String title,
            @NotNull @JdbcType(PostgreSQLEnumJdbcType.class) DocumentStatus currentStatus,
            Integer counterpartyId,
            @PastOrPresent OffsetDateTime deliveredAt,
            @NotNull @PositiveOrZero BigDecimal totalSumWithoutVat,
            @NotNull @PositiveOrZero BigDecimal totalSumWithVat
    ) {}

    public record InboundReceiptUpdateRequest(
            @NotBlank @Pattern(regexp = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9#№ '-]+") @Size(max=100) String title,
            @NotNull Integer counterpartyId,
            @PastOrPresent OffsetDateTime deliveredAt
    ) {}

    public record InboundReceiptResponse(
            Long id,
            String title,
            DocumentStatus currentStatus,
            OffsetDateTime createdAt,
            String createdByEmail,
            OffsetDateTime updatedAt,
            String updatedByEmail,
            String counterpartyEmail,
            OffsetDateTime deliveredAt,
            BigDecimal totalSumWithoutVat,
            BigDecimal totalSumWithVat
    ) {

        public static InboundReceiptResponse toResponse(InboundReceipt receipt) {

            String userOnCreateEmail = receipt.getCreatedBy().getActor().getEmailAddress();
            String userOnUpdateEmail = receipt.getUpdatedBy().getActor().getEmailAddress();
            String counterpartyEmail = receipt.getCounterparty().getEmailAddress();

            return new InboundReceiptResponse(
                    receipt.getId(),
                    receipt.getTitle(),
                    receipt.getCurrentStatus(),
                    receipt.getCreatedAt(),
                    userOnCreateEmail,
                    receipt.getUpdatedAt(),
                    userOnUpdateEmail,
                    counterpartyEmail,
                    receipt.getDeliveredAt(),
                    receipt.getTotalSumWithoutVat(),
                    receipt.getTotalSumWithVat()
            );
        }

    }

    public record InboundReceiptItemRequest(
            @NotNull Long productId,
            @NotBlank @Size(max=50) String batchNumber,
            LocalDate expiryDate,
            @NotNull @PositiveOrZero BigDecimal unitPrice,
            @NotNull @PositiveOrZero BigDecimal qtyAccepted,
            @NotNull @PositiveOrZero BigDecimal qtyDelivered,
            @Size(max=100) String reasonOfDeviation,
            @NotNull @PositiveOrZero BigDecimal vatPercentage
            ) {}

    public record InboundReceiptItemResponse(
            Long inboundReceiptId,
            Long batchId,
            BigDecimal priceWithoutVat,
            BigDecimal priceWithVat,
            BigDecimal qtyAccepted,
            BigDecimal qtyDelivered,
            BigDecimal qtyDeviation,
            BigDecimal vatPercentage
    ) {

        public static InboundReceiptItemResponse toResponse(InboundReceiptItem item,
                                                            BigDecimal vatPercentage) {
            return new InboundReceiptItemResponse(
                    item.getInboundReceipt().getId(),
                    item.getBatch().getId(),
                    item.getPriceWithoutVat(),
                    item.getPriceWithVat(),
                    item.getQtyAccepted(),
                    item.getQtyDelivered(),
                    item.getQtyDeviation(),
                    vatPercentage
            );
        }

    }
}
