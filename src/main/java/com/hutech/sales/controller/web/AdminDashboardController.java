package com.hutech.sales.controller.web;

import com.hutech.sales.service.DashboardService;
import com.hutech.sales.service.OrderService;
import com.hutech.sales.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;
    private final ProductService productService;
    private final OrderService orderService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("lowStockProducts", productService.findLowStockProducts(5));
        model.addAttribute("recentOrders", orderService.findRecentOrders());
        return "admin/dashboard";
    }
}
