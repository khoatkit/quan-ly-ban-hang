package com.hutech.sales.repository;

import com.hutech.sales.model.Order;
import com.hutech.sales.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderCode(String orderCode);
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    Page<Order> findByOrderCodeContainingIgnoreCaseOrCustomerFullNameContainingIgnoreCase(
            String orderCode, String customerName, Pageable pageable);
    Page<Order> findByCustomerUserUsername(String username, Pageable pageable);
    List<Order> findTop5ByOrderByOrderDateDesc();
    long countByStatus(OrderStatus status);
}
