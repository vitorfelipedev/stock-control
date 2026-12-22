package dev.vitor.stock_control.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.admin-seed")
public record AdminSeedRecord(
        @NotBlank
        @Size(min = 2, max = 60)
        String name,

        @NotBlank
        @Email
        @Size(min = 6, max = 254)
        String email,

        @NotBlank
        @Size(min = 8)
        String password
) {
}
