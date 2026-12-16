package dev.vitor.stock_control.mapper;

import dev.vitor.stock_control.dto.StockMovementRequestDTO;
import dev.vitor.stock_control.dto.StockMovementResponseDTO;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {
    public StockMovement toEntity(StockMovementRequestDTO dto,Product product) {
        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(dto.movementType());
        movement.setQtde(dto.qtde());
        movement.setReason(dto.reason());

        return movement;
    }

    public StockMovementResponseDTO toResponse(StockMovement movement) {
        return new StockMovementResponseDTO(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getMovementType(),
                movement.getQtde(),
                movement.getReason(),
                movement.getCreatedAt()
        );
    }
}