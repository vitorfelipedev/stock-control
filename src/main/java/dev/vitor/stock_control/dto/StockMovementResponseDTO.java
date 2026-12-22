package dev.vitor.stock_control.dto;

import dev.vitor.stock_control.entity.MovementType;

import java.math.BigDecimal;
import java.time.Instant;

public record StockMovementResponseDTO(
        Long id,
        Long productId,
        MovementType movementType,
        Long performedById,
        String performedByName,
        BigDecimal qtde,
        String reason,
        Instant createdAt
) {

}
