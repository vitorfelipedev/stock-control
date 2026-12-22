package dev.vitor.stock_control.service;

import dev.vitor.stock_control.dto.StockMovementRequestDTO;
import dev.vitor.stock_control.dto.StockMovementResponseDTO;
import dev.vitor.stock_control.entity.MovementType;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.entity.StockMovement;
import dev.vitor.stock_control.entity.User;
import dev.vitor.stock_control.exception.BusinessRuleException;
import dev.vitor.stock_control.exception.ResourceNotFoundException;
import dev.vitor.stock_control.mapper.StockMovementMapper;
import dev.vitor.stock_control.repository.ProductRepository;
import dev.vitor.stock_control.repository.StockMovementRepository;
import dev.vitor.stock_control.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockMovementService {
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;
    private final UserRepository userRepository;

    public StockMovementService(StockMovementRepository stockMovementRepository, ProductRepository productRepository, StockMovementMapper stockMovementMapper, UserRepository userRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.stockMovementMapper = stockMovementMapper;
        this.userRepository = userRepository;
    }

    @Transactional
    public StockMovementResponseDTO registerMovement(StockMovementRequestDTO dto){
        Product product = productRepository.findByIdAndActiveTrueForUpdate(dto.productId()).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado: " + dto.productId()));
        if(dto.movementType() == MovementType.IN){
            product.setQuantity(product.getQuantity().add(dto.qtde()));
        } else if (dto.movementType() == MovementType.OUT) {
            if(product.getQuantity().compareTo(dto.qtde()) < 0){
                throw new BusinessRuleException("Estoque Insuficiente...");
            }
            product.setQuantity(product.getQuantity().subtract(dto.qtde()));
        }
        User performedBy = getAuthenticatedUser();
        StockMovement stockMovement = stockMovementMapper.toEntity(dto, product, performedBy);
        StockMovement saved = stockMovementRepository.save(stockMovement);
        return stockMovementMapper.toResponse(saved);
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = (authentication != null) ? authentication.getName() : null;
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado: " + email));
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