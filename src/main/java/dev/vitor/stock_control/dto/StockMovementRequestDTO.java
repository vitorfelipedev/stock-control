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
        @DecimalMin(value = "0.0001", message = "A quantidade de movimentação deve ser no mínimo 0,0001")
        @Digits(integer = 11, fraction = 4, message = "A quantidade deve ter no máximo 11 dígitos inteiros e 4 decimais")
        BigDecimal qtde,

        @NotBlank
        @Size(min = 5, max = 255)
        String reason
) {
}
