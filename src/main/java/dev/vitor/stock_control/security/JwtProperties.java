package dev.vitor.stock_control.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        @NotBlank
        @Size(min = 32, message = "A chave JWT deve ter no mínimo 32 caracteres")
        String secret,

        @NotNull
        @Positive
        Integer expirationSeconds
) {
}
