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

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String description,

        @NotBlank(message = "A unidade é obrigatória")
        @Size(min = 1, max = 3, message = "A unidade deve ter entre 1 e 3 caracteres")
        String und,

        @NotNull
        @DecimalMin(value = "0.01", message = "O preço deve ser no mínimo R$ 0,01")
        @Digits(integer = 15, fraction = 4, message = "O preço deve ter no máximo 15 dígitos inteiros e 4 decimais")
        BigDecimal price,

        @NotNull
        @DecimalMin(value = "0.0", message = "A quantidade deve ser pelo menos 0,0")
        @Digits(integer = 11, fraction = 4, message = "O estoque mínimo deve ter no máximo 11 dígitos inteiros e 4 decimais")
        BigDecimal minStock,

        @Positive
        @Digits(integer = 11, fraction = 4, message = "O estoque máximo deve ter no máximo 11 dígitos inteiros e 4 decimais")
        BigDecimal maxStock
) {

}
