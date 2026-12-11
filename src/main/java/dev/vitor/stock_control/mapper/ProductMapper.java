package dev.vitor.stock_control.mapper;

import dev.vitor.stock_control.dto.ProductRequestDTO;
import dev.vitor.stock_control.dto.ProductResponseDTO;
import dev.vitor.stock_control.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDTO dto) {
        Product product = new Product();
        product.setSku(dto.sku());
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setUnd(dto.und());
        product.setPrice(dto.price());
        product.setMinStock(dto.minStock());
        product.setMaxStock(dto.maxStock());
        return product;
    }

    public ProductResponseDTO toResponse(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getUnd(),
                product.getPrice(),
                product.getQuantity(),
                product.getMinStock(),
                product.getMaxStock(),
                product.getActive(),
                product.getCreatedAt()
        );
    }
}