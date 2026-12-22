package dev.vitor.stock_control.service;

import dev.vitor.stock_control.dto.ProductRequestDTO;
import dev.vitor.stock_control.dto.ProductResponseDTO;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.exception.BusinessRuleException;
import dev.vitor.stock_control.exception.ResourceNotFoundException;
import dev.vitor.stock_control.mapper.ProductMapper;
import dev.vitor.stock_control.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO dto){
        if(productRepository.existsBySku(dto.sku())){
            throw new BusinessRuleException("Já existe um produto cadastrado com o SKU: " + dto.sku());
        }
        if(dto.maxStock() != null && dto.minStock().compareTo(dto.maxStock()) > 0){
            throw new BusinessRuleException("O mínimo de estoque precisa ser igual ou menor ao máximo.");
        }

        Product product = productMapper.toEntity(dto);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> findAll(Pageable pageable){
        return productRepository.findAllByActiveTrue(pageable).map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado: " + id
                ));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO dto){
        Product product = productRepository.findByIdAndActiveTrue(id).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado: " + id));
        if(productRepository.existsBySkuAndIdNot(dto.sku(), id)){
            throw new BusinessRuleException("Já existe um produto cadastrado com o SKU: " + dto.sku());
        }
        if(dto.maxStock() != null && dto.minStock().compareTo(dto.maxStock()) > 0){
            throw new BusinessRuleException("O mínimo de estoque precisa ser igual ou menor ao máximo.");
        }
        product.setSku(dto.sku());
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setUnd(dto.und());
        product.setPrice(dto.price());
        product.setMinStock(dto.minStock());
        product.setMaxStock(dto.maxStock());
        Product saved = productRepository.save(product);
        return  productMapper.toResponse(saved);
    }

    @Transactional
    public ProductResponseDTO deactivate(Long id){
        Product product = productRepository.findByIdAndActiveTrue(id).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado: " + id));
        product.setActive(false);
        Product saved = productRepository.save(product);
        return  productMapper.toResponse(saved);
    }

    @Transactional
    public ProductResponseDTO activate(Long id){
        Product product = productRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado: " + id));
        product.setActive(true);
        Product saved = productRepository.save(product);
        return  productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public  Page<ProductResponseDTO> findLowStock(Pageable pageable){
        return productRepository.findLowStock(pageable).map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public  Page<ProductResponseDTO> findHighStock(Pageable pageable){
        return productRepository.findHighStock(pageable).map(productMapper::toResponse);
    }
}