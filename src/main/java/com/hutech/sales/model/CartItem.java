package com.hutech.sales.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * POJO đại diện cho một dòng sản phẩm trong giỏ hàng lưu theo HTTP Session (Bài 7).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem implements Serializable {
    private Long productId;
    private String sku;
    private String productName;
    private String imageUrl;
    private BigDecimal price;
    private int quantity;
    private int availableStock;

    public BigDecimal getLineTotal() {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
