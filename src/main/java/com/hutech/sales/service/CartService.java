package com.hutech.sales.service;

import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.model.CartItem;
import com.hutech.sales.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng lưu theo phiên làm việc HTTP Session (@SessionScope - Bài 3 & Bài 7).
 */
@Service
@SessionScope
public class CartService implements Serializable {

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void addToCart(Product product, int quantity) {
        if (quantity <= 0) {
            return;
        }
        int existingQty = items.containsKey(product.getId()) ? items.get(product.getId()).getQuantity() : 0;
        int targetQty = existingQty + quantity;

        if (product.getStockQuantity() < targetQty) {
            throw new InsufficientStockException(
                    String.format("Sản phẩm '%s' chỉ còn %d sản phẩm trong kho (bạn đang chọn tổng cộng %d).",
                            product.getName(), product.getStockQuantity(), targetQty)
            );
        }

        if (items.containsKey(product.getId())) {
            CartItem item = items.get(product.getId());
            item.setQuantity(targetQty);
            item.setAvailableStock(product.getStockQuantity());
            item.setPrice(product.getPrice());
        } else {
            items.put(product.getId(), CartItem.builder()
                    .productId(product.getId())
                    .sku(product.getSku())
                    .productName(product.getName())
                    .imageUrl(product.getImageUrl())
                    .price(product.getPrice())
                    .quantity(quantity)
                    .availableStock(product.getStockQuantity())
                    .build());
        }
    }

    public void updateQuantity(Product product, int quantity) {
        if (!items.containsKey(product.getId())) {
            return;
        }
        if (quantity <= 0) {
            items.remove(product.getId());
            return;
        }
        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    String.format("Sản phẩm '%s' chỉ còn %d sản phẩm trong kho.",
                            product.getName(), product.getStockQuantity())
            );
        }
        CartItem item = items.get(product.getId());
        item.setQuantity(quantity);
        item.setAvailableStock(product.getStockQuantity());
        item.setPrice(product.getPrice());
    }

    public void removeFromCart(Long productId) {
        items.remove(productId);
    }

    public void clearCart() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getTotalAmount() {
        return items.values().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
