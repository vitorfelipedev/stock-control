package dev.vitor.stock_control.repository;

import dev.vitor.stock_control.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByProductIdOrderByCreatedAtDesc(Long id);
}
