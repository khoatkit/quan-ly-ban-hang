package com.hutech.sales.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardStats {
    private long totalProducts;
    private long lowStockProducts;
    private long totalCustomers;
    private long totalOrders;
    private long pendingOrders;
    private long completedOrders;
    private long paidInvoices;
    private BigDecimal totalRevenue;
}
