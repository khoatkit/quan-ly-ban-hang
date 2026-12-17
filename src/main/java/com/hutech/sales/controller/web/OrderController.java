package com.hutech.sales.controller.web;

import com.hutech.sales.dto.CheckoutRequest;
import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Order;
import com.hutech.sales.model.OrderStatus;
import com.hutech.sales.model.PaymentMethod;
import com.hutech.sales.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller đơn hàng phía Khách hàng: thanh toán từ giỏ hàng và xem lịch sử đơn của chính mình.
 */
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final CustomerService customerService;
    private final InvoiceService invoiceService;

    @GetMapping
    public String myOrders(@RequestParam(defaultValue = "0") int page, Authentication authentication, Model model) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), 10, Sort.by("orderDate").descending());
        Page<Order> orderPage = orderService.findOrdersByUsername(authentication.getName(), pageable);
        model.addAttribute("orderPage", orderPage);
        return "orders/list";
    }

    @GetMapping("/checkout")
    public String checkoutPage(Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        if (cartService.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống. Vui lòng chọn sản phẩm trước.");
            return "redirect:/";
        }

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        customerService.findByUsername(authentication.getName()).ifPresent(customer -> {
            checkoutRequest.setCustomerId(customer.getId());
            checkoutRequest.setCustomerName(customer.getFullName());
            checkoutRequest.setCustomerPhone(customer.getPhone());
            checkoutRequest.setCustomerEmail(customer.getEmail());
            checkoutRequest.setShippingAddress(customer.getAddress());
        });

        model.addAttribute("checkoutRequest", checkoutRequest);
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getTotalAmount());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "orders/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(
            @Valid @ModelAttribute("checkoutRequest") CheckoutRequest request,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("cartItems", cartService.getItems());
            model.addAttribute("totalAmount", cartService.getTotalAmount());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "orders/checkout";
        }

        try {
            Order order = orderService.createOrderFromCart(cartService.getItems(), request, authentication.getName());
            cartService.clearCart();
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đặt hàng thành công! Mã đơn hàng: " + order.getOrderCode());
            return "redirect:/orders/" + order.getId();
        } catch (InsufficientStockException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cartItems", cartService.getItems());
            model.addAttribute("totalAmount", cartService.getTotalAmount());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "orders/checkout";
        }
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Authentication authentication,
                              Model model, RedirectAttributes redirectAttributes) {
        Order order;
        try {
            order = orderService.findById(id);
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/orders";
        }
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (!isAdmin && !orderService.isOwnedBy(order, authentication.getName())) {
            return "redirect:/error/403";
        }

        model.addAttribute("order", order);
        model.addAttribute("invoice", invoiceService.findByOrderId(order.getId()).orElse(null));
        return "orders/detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.findById(id);
            boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
            if (!isAdmin && !orderService.isOwnedBy(order, authentication.getName())) {
                return "redirect:/error/403";
            }
            if (order.getStatus() != OrderStatus.PENDING) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Chỉ có thể hủy đơn hàng khi đang ở trạng thái Chờ xử lý.");
                return "redirect:/orders/" + id;
            }
            orderService.updateOrderStatus(id, OrderStatus.CANCELLED);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã hủy đơn hàng " + order.getOrderCode() + " và hoàn trả tồn kho.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
