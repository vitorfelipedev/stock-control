package dev.vitor.stock_control.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank(message = "O sku é obrigatório")
        @Size(min = 3, max = 15, message = "O sku deve ter entre 3 e 15 caracteres")
        String sku,

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
        String name,

        String description,

        @NotBlank(message = "A unidade é obrigatória")
        @Size(min = 1, max = 3, message = "A unidade deve ter entre 1 e 3 caracteres")
        String und,

        @NotNull
        @DecimalMin(value = "0.01", message = "O preço deve ser no mínimo R$ 0,01")
        BigDecimal price,

        @NotNull
        @DecimalMin(value = "0.0", message = "A quantidade deve ser pelo menos 0,0")
        BigDecimal minStock,

        @Positive
        BigDecimal maxStock
) {

}
