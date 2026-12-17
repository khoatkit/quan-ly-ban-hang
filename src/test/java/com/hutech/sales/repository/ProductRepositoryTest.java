package com.hutech.sales.repository;

import com.hutech.sales.model.Category;
import com.hutech.sales.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration Test tầng Repository với H2 In-Memory Database (@DataJpaTest - Bài 8).
 */
@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @DisplayName("Tìm kiếm sản phẩm theo từ khóa không phân biệt hoa thường")
    void findByActiveTrueAndNameContainingIgnoreCase_shouldReturnMatchingProducts() {
        Category phone = entityManager.persistAndFlush(
                Category.builder().name("Điện thoại").description("Smartphone").build());

        entityManager.persistAndFlush(Product.builder()
                .sku("TEST-01").name("iPhone 16 Pro Max")
                .price(new BigDecimal("34990000")).stockQuantity(10)
                .active(true).category(phone).build());

        entityManager.persistAndFlush(Product.builder()
                .sku("TEST-02").name("Samsung Galaxy S24")
                .price(new BigDecimal("25990000")).stockQuantity(8)
                .active(true).category(phone).build());

        Page<Product> results = productRepository.findByActiveTrueAndNameContainingIgnoreCase(
                "iphone", PageRequest.of(0, 10));

        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).getSku()).isEqualTo("TEST-01");
    }
}
