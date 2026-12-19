package dev.vitor.stock_control.dto;

import dev.vitor.stock_control.entity.Role;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        Integer expiresIn,
        Role role
) {
}
