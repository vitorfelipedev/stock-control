package dev.vitor.stock_control.controller;

import dev.vitor.stock_control.dto.StockMovementRequestDTO;
import dev.vitor.stock_control.dto.StockMovementResponseDTO;
import dev.vitor.stock_control.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movements")
public class StockMovementController {
    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping
    public ResponseEntity<StockMovementResponseDTO> registerMovement(@Valid @RequestBody StockMovementRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockMovementService.registerMovement(dto));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponseDTO>> listMovement(@PathVariable Long productId){
        return ResponseEntity.ok(stockMovementService.findByProductId(productId));
    }
}