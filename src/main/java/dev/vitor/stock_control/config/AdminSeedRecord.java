package dev.vitor.stock_control.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.admin-seed")
public record AdminSeedRecord(
        String name,
        String email,
        String password
) {
}
