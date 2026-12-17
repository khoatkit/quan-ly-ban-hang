package com.hutech.sales.service;

import com.hutech.sales.dto.DashboardStats;
import com.hutech.sales.model.OrderStatus;
import com.hutech.sales.model.PaymentStatus;
import com.hutech.sales.repository.CustomerRepository;
import com.hutech.sales.repository.InvoiceRepository;
import com.hutech.sales.repository.OrderRepository;
import com.hutech.sales.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;

    public DashboardStats getStats() {
        BigDecimal revenue = invoiceRepository.sumTotalAmountByPaymentStatus(PaymentStatus.PAID);
        return DashboardStats.builder()
                .totalProducts(productRepository.countByActiveTrue())
                .lowStockProducts(productRepository.countByActiveTrueAndStockQuantityLessThanEqual(5))
                .totalCustomers(customerRepository.count())
                .totalOrders(orderRepository.count())
                .pendingOrders(orderRepository.countByStatus(OrderStatus.PENDING))
                .completedOrders(orderRepository.countByStatus(OrderStatus.COMPLETED))
                .paidInvoices(invoiceRepository.countByPaymentStatus(PaymentStatus.PAID))
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }
}
