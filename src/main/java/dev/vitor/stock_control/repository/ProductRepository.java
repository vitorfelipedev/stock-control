package dev.vitor.stock_control.repository;

import dev.vitor.stock_control.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
    Page<Product> findAllByActiveTrue(Pageable pageable);
    Optional<Product> findByIdAndActiveTrue(Long id);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.quantity <= p.minStock")
    Page<Product> findLowStock(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.quantity >= p.maxStock")
    Page<Product> findHighStock(Pageable pageable);

}