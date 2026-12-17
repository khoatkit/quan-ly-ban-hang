package com.hutech.sales.repository;

import com.hutech.sales.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCase(String sku);

    Page<Product> findByActiveTrue(Pageable pageable);
    Page<Product> findByActiveTrueAndNameContainingIgnoreCase(String keyword, Pageable pageable);
    Page<Product> findByActiveTrueAndCategoryId(Long categoryId, Pageable pageable);
    Page<Product> findByActiveTrueAndCategoryIdAndNameContainingIgnoreCase(Long categoryId, String keyword, Pageable pageable);

    List<Product> findByActiveTrueOrderByNameAsc();
    List<Product> findByActiveTrueAndStockQuantityLessThanEqualOrderByStockQuantityAsc(int threshold);

    long countByActiveTrue();
    long countByActiveTrueAndStockQuantityLessThanEqual(int threshold);
    List<Product> findTop4ByActiveTrueAndCategoryIdAndIdNotOrderByIdDesc(Long categoryId, Long excludeId);
    long countByCategoryId(Long categoryId);
}
