package com.hutech.sales.controller.web;

import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.model.Product;
import com.hutech.sales.service.CartService;
import com.hutech.sales.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final ProductService productService;

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getTotalAmount());
        model.addAttribute("totalQuantity", cartService.getTotalQuantity());
        return "cart/view";
    }

    @PostMapping("/add/{productId}")
    public String addToCart(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(required = false) String redirectUrl,
            RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.findById(productId);
            cartService.addToCart(product, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm '" + product.getName() + "' vào giỏ hàng.");
        } catch (InsufficientStockException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        if (redirectUrl != null && redirectUrl.startsWith("/") && !redirectUrl.startsWith("//")) {
            return "redirect:" + redirectUrl;
        }
        return "redirect:/";
    }

    @PostMapping("/update/{productId}")
    public String updateQuantity(
            @PathVariable Long productId,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.findById(productId);
            cartService.updateQuantity(product, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật số lượng giỏ hàng.");
        } catch (InsufficientStockException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeItem(@PathVariable Long productId, RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(productId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        cartService.clearCart();
        redirectAttributes.addFlashAttribute("successMessage", "Đã làm trống giỏ hàng.");
        return "redirect:/cart";
    }
}
