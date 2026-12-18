package dev.vitor.stock_control.service;

import dev.vitor.stock_control.dto.StockMovementRequestDTO;
import dev.vitor.stock_control.dto.StockMovementResponseDTO;
import dev.vitor.stock_control.entity.MovementType;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.entity.StockMovement;
import dev.vitor.stock_control.exception.BusinessRuleException;
import dev.vitor.stock_control.exception.ResourceNotFoundException;
import dev.vitor.stock_control.mapper.StockMovementMapper;
import dev.vitor.stock_control.repository.ProductRepository;
import dev.vitor.stock_control.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

@Service
public class StockMovementService {
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

    public StockMovementService(StockMovementRepository stockMovementRepository, ProductRepository productRepository, StockMovementMapper stockMovementMapper) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.stockMovementMapper = stockMovementMapper;
    }

    @Transactional
    public StockMovementResponseDTO registerMovement(StockMovementRequestDTO dto){
        Product product = productRepository.findByIdAndActiveTrue(dto.productId()).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado: " + dto.productId()));
        if(dto.movementType() == MovementType.IN){
            product.setQuantity(product.getQuantity().add(dto.qtde()));
        } else if (dto.movementType() == MovementType.OUT) {
            if(product.getQuantity().compareTo(dto.qtde()) < 0){
                throw new BusinessRuleException("Estoque Insuficiente...");
            }
            product.setQuantity(product.getQuantity().subtract(dto.qtde()));
        }
        StockMovement stockMovement = stockMovementMapper.toEntity(dto, product);
        StockMovement saved = stockMovementRepository.save(stockMovement);
        return stockMovementMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> findByProductId(Long productId){
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Produto não encontrado: " + productId);
        }
        List<StockMovement> stockMovements = stockMovementRepository.findAllByProductIdOrderByCreatedAtDesc(productId);
        return stockMovements.stream().map(stockMovementMapper::toResponse).toList();
    }
}