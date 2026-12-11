package dev.vitor.stock_control.dto;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponseDTO(
        Long id,
        String sku,
        String name,
        String description,
        String und,
        BigDecimal price,
        BigDecimal quantity,
        BigDecimal minStock,
        BigDecimal maxStock,
        Boolean active,
        Instant createdAt
) {
}
