package com.hutech.sales.controller.web;

import com.hutech.sales.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Tự động truyền số lượng sản phẩm trong giỏ hàng lên thanh điều hướng (layout.html).
 */
@ControllerAdvice(basePackages = "com.hutech.sales.controller.web")
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final CartService cartService;

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cartService.getTotalQuantity();
    }
}
