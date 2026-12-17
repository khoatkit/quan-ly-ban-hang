package com.hutech.sales.controller.web;

import com.hutech.sales.dto.DirectOrderRequest;
import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.exception.InvalidOrderStatusException;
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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;
    private final CustomerService customerService;
    private final ProductService productService;
    private final InvoiceService invoiceService;

    @GetMapping
    public String listOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        PageRequest pageable = PageRequest.of(Math.max(page, 0), 10, Sort.by("orderDate").descending());
        Page<Order> orderPage = orderService.searchOrders(keyword, status, pageable);

        model.addAttribute("orderPage", orderPage);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);
        return "admin/orders/list";
    }

    @GetMapping("/create")
    public String directOrderForm(Model model) {
        DirectOrderRequest request = new DirectOrderRequest();
        request.getItems().add(new DirectOrderRequest.OrderItemRequest());
        model.addAttribute("orderRequest", request);
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("products", productService.findAllActive());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "admin/orders/create";
    }

    @PostMapping("/create")
    public String submitDirectOrder(
            @Valid @ModelAttribute("orderRequest") DirectOrderRequest request,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("customers", customerService.findAll());
            model.addAttribute("products", productService.findAllActive());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "admin/orders/create";
        }
        try {
            Order order = orderService.createDirectOrder(request, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tạo đơn hàng tại quầy thành công! Mã đơn: " + order.getOrderCode());
            return "redirect:/admin/orders/" + order.getId();
        } catch (InsufficientStockException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("customers", customerService.findAll());
            model.addAttribute("products", productService.findAllActive());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "admin/orders/create";
        }
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("invoice", invoiceService.findByOrderId(order.getId()).orElse(null));
        model.addAttribute("allowedNextStatuses", order.getStatus().getAllowedNextStatuses());
        return "admin/orders/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            RedirectAttributes redirectAttributes) {
        try {
            Order updated = orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật trạng thái đơn " + updated.getOrderCode() + " sang: " + status.getDisplayName());
        } catch (InvalidOrderStatusException | BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}
