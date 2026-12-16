package dev.vitor.stock_control.dto;

import dev.vitor.stock_control.entity.MovementType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record StockMovementRequestDTO(
        @NotNull
        @Positive
        Long productId,

        @NotNull
        MovementType movementType,

        @NotNull
        @DecimalMin(value = "0.0001", message = "A quantidade de movimentação deve ser de pelo menos 1")
        BigDecimal qtde,

        @NotBlank
        @Size(min = 5, max = 255)
        String reason
) {
}
