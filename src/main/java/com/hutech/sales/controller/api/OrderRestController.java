package com.hutech.sales.controller.api;

import com.hutech.sales.model.Order;
import com.hutech.sales.model.OrderStatus;
import com.hutech.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API tra cứu đơn hàng và cập nhật trạng thái đơn (minh họa Bài 2).
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    public Map<String, Object> getOrderSummary(@PathVariable Long id) {
        Order order = orderService.findById(id);
        return Map.of(
                "id", order.getId(),
                "orderCode", order.getOrderCode(),
                "customerName", order.getCustomer().getFullName(),
                "status", order.getStatus().name(),
                "statusDisplay", order.getStatus().getDisplayName(),
                "subtotal", order.getSubtotal(),
                "discountAmount", order.getDiscountAmount(),
                "totalAmount", order.getTotalAmount()
        );
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        Order updated = orderService.updateOrderStatus(id, status);
        return Map.of(
                "orderCode", updated.getOrderCode(),
                "newStatus", updated.getStatus().name(),
                "statusDisplay", updated.getStatus().getDisplayName()
        );
    }
}
