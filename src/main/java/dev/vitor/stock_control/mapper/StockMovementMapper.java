package dev.vitor.stock_control.mapper;

import dev.vitor.stock_control.dto.StockMovementRequestDTO;
import dev.vitor.stock_control.dto.StockMovementResponseDTO;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.entity.StockMovement;
import dev.vitor.stock_control.entity.User;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {
    public StockMovement toEntity(StockMovementRequestDTO dto,Product product, User performedBy) {
        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setPerformedBy(performedBy);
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
                movement.getPerformedBy().getId(),
                movement.getPerformedBy().getName(),
                movement.getQtde(),
                movement.getReason(),
                movement.getCreatedAt()
        );
    }
}