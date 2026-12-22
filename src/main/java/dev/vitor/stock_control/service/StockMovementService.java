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
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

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
                throw new BusinessRuleException(
                        "Estoque insuficiente para o produto " + product.getSku()
                                + ". Disponível: " + product.getQuantity()
                                + ", solicitado: " + dto.qtde()
                );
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
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Usuário não autenticado");
        }
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            Object rawId = jwt.getClaim("userId");
            if (rawId instanceof Number number) {
                return userRepository.findById(number.longValue())
                        .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Usuário autenticado não encontrado"));
            }
        }
        String email = authentication.getName();
        if (email == null || email.isBlank()) {
            throw new AuthenticationCredentialsNotFoundException("Usuário não autenticado");
        }
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Usuário autenticado não encontrado"));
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