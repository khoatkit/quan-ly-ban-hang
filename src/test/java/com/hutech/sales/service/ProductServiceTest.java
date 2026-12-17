package com.hutech.sales.service;

import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.model.Category;
import com.hutech.sales.model.Product;
import com.hutech.sales.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        Category laptop = Category.builder().id(1L).name("Laptop").build();
        sampleProduct = Product.builder()
                .id(1L)
                .sku("LP-001")
                .name("MacBook Air M3")
                .price(new BigDecimal("27990000"))
                .stockQuantity(10)
                .active(true)
                .category(laptop)
                .build();
    }

    @Test
    @DisplayName("Trừ tồn kho thành công khi số lượng đặt <= tồn kho")
    void decreaseStock_whenEnoughStock_shouldReduceQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        productService.decreaseStock(1L, 3);

        assertThat(sampleProduct.getStockQuantity()).isEqualTo(7);
        verify(productRepository, times(1)).save(sampleProduct);
    }

    @Test
    @DisplayName("Ném ngoại lệ InsufficientStockException khi vượt quá tồn kho")
    void decreaseStock_whenInsufficientStock_shouldThrowException() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        assertThatThrownBy(() -> productService.decreaseStock(1L, 15))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("không đủ tồn kho");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Hoàn trả tồn kho thành công khi hủy đơn hàng")
    void restoreStock_shouldIncreaseQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        productService.restoreStock(1L, 4);

        assertThat(sampleProduct.getStockQuantity()).isEqualTo(14);
        verify(productRepository).save(sampleProduct);
    }
}
