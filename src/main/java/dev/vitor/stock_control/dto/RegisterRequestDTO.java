package dev.vitor.stock_control.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank
        @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres")
        String name,

        @NotBlank
        @Email
        @Size(min = 6, max = 254, message = "O email deve ter entre 6 e 254 caracteres")
        String email,

        @NotBlank
        @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres")
        String password
        ){
}
