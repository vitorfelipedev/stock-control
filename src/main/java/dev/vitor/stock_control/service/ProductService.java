package dev.vitor.stock_control.service;

import dev.vitor.stock_control.dto.ProductRequestDTO;
import dev.vitor.stock_control.dto.ProductResponseDTO;
import dev.vitor.stock_control.entity.Product;
import dev.vitor.stock_control.mapper.ProductMapper;
import dev.vitor.stock_control.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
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
            throw new RuntimeException("O produto já existe");
        }

        Product product = productMapper.toEntity(dto);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAll(){
        return productRepository.findAllByActiveTrue().stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Produto não encontrado: " + id
                ));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO dto){
        Product product = productRepository.findByIdAndActiveTrue(id).orElseThrow(()->new EntityNotFoundException("Produto não encontrado: " + id));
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
        Product product = productRepository.findByIdAndActiveTrue(id).orElseThrow(()->new EntityNotFoundException("Produto não encontrado: " + id));
        product.setActive(false);
        Product saved = productRepository.save(product);
        return  productMapper.toResponse(saved);
    }

    @Transactional
    public ProductResponseDTO activate(Long id){
        Product product = productRepository.findById(id).orElseThrow(()->new EntityNotFoundException("Produto não encontrado: " + id));
        product.setActive(true);
        Product saved = productRepository.save(product);
        return  productMapper.toResponse(saved);
    }
}