package dev.vitor.stock_control.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(
        @NotBlank
        @Email
        @Size(min = 6, max = 254, message = "O email deve ter entre 6 e 254 caracteres")
        String email,

        @NotBlank
        String password
) {
}
