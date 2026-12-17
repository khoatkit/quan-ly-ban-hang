package com.hutech.sales.service;

import com.hutech.sales.dto.CheckoutRequest;
import com.hutech.sales.dto.DirectOrderRequest;
import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.InvalidOrderStatusException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.*;
import com.hutech.sales.repository.CustomerRepository;
import com.hutech.sales.repository.OrderRepository;
import com.hutech.sales.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Service xử lý 3 nghiệp vụ cốt lõi của đề tài Quản lý Bán hàng:
 * 1. Kiểm tra tồn kho và trừ/hoàn tồn kho an toàn trong Transaction (@Transactional)
 * 2. Tính thành tiền từng dòng, tạm tính, giảm giá và tổng tiền đơn hàng
 * 3. Cập nhật trạng thái đơn hàng theo vòng đời hợp lệ & đồng bộ Hóa đơn
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final InvoiceService invoiceService;

    public Page<Order> searchOrders(String keyword, OrderStatus status, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            String term = keyword.trim();
            return orderRepository.findByOrderCodeContainingIgnoreCaseOrCustomerFullNameContainingIgnoreCase(
                    term, term, pageable);
        }
        if (status != null) {
            return orderRepository.findByStatus(status, pageable);
        }
        return orderRepository.findAll(pageable);
    }

    public Page<Order> findOrdersByUsername(String username, Pageable pageable) {
        return orderRepository.findByCustomerUserUsername(username, pageable);
    }

    public List<Order> findRecentOrders() {
        return orderRepository.findTop5ByOrderByOrderDateDesc();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng có ID = " + id));
    }

    public boolean isOwnedBy(Order order, String username) {
        if (order == null || username == null) {
            return false;
        }
        boolean matchCustomer = order.getCustomer() != null
                && order.getCustomer().getUser() != null
                && username.equals(order.getCustomer().getUser().getUsername());
        boolean matchCreator = order.getCreatedBy() != null
                && username.equals(order.getCreatedBy().getUsername());
        return matchCustomer || matchCreator;
    }

    /**
     * Tạo đơn hàng từ Giỏ hàng (Checkout - Bài 7).
     * Toàn bộ thao tác kiểm tra tồn kho, trừ kho, lưu đơn và tạo hóa đơn chạy trong 1 Transaction.
     */
    @Transactional
    public Order createOrderFromCart(List<CartItem> cartItems, CheckoutRequest request, String currentUsername) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessException("Giỏ hàng đang trống, không thể đặt hàng.");
        }

        User currentUser = currentUsername != null
                ? userRepository.findByUsername(currentUsername).orElse(null)
                : null;

        Customer customer = resolveOrCreateCustomer(request, currentUser);

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .customer(customer)
                .createdBy(currentUser)
                .build();

        // Bước 1 & 2: Kiểm tra tồn kho từng sản phẩm, trừ kho và tính thành tiền từng dòng
        for (CartItem cartItem : cartItems) {
            Product product = productService.findById(cartItem.getProductId());
            productService.validateStockAvailability(product, cartItem.getQuantity());
            productService.decreaseStock(product.getId(), cartItem.getQuantity());

            OrderDetail detail = OrderDetail.builder()
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            detail.calculateLineTotal();
            order.addOrderDetail(detail);
        }

        // Bước 3: Tính tổng tiền đơn hàng
        order.recalculateTotals();
        Order savedOrder = orderRepository.save(order);

        // Bước 4: Tự động phát hành Hóa đơn (trạng thái UNPAID)
        invoiceService.createInvoiceForOrder(savedOrder, request.getPaymentMethod());

        return savedOrder;
    }

    /**
     * Tạo đơn hàng trực tiếp dành cho Admin (bán tại quầy / nhập đơn hộ khách).
     */
    @Transactional
    public Order createDirectOrder(DirectOrderRequest request, String adminUsername) {
        List<DirectOrderRequest.OrderItemRequest> validItems = request.getItems().stream()
                .filter(i -> i.getProductId() != null && i.getQuantity() != null && i.getQuantity() > 0)
                .toList();

        if (validItems.isEmpty()) {
            throw new BusinessException("Đơn hàng phải có ít nhất một sản phẩm với số lượng lớn hơn 0.");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có ID = " + request.getCustomerId()));

        User createdBy = adminUsername != null
                ? userRepository.findByUsername(adminUsername).orElse(null)
                : null;

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .customer(customer)
                .createdBy(createdBy)
                .build();

        for (DirectOrderRequest.OrderItemRequest item : validItems) {
            Product product = productService.findById(item.getProductId());
            productService.validateStockAvailability(product, item.getQuantity());
            productService.decreaseStock(product.getId(), item.getQuantity());

            OrderDetail detail = OrderDetail.builder()
                    .product(product)
                    .quantity(item.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            detail.calculateLineTotal();
            order.addOrderDetail(detail);
        }

        order.recalculateTotals();
        Order savedOrder = orderRepository.save(order);
        invoiceService.createInvoiceForOrder(savedOrder, request.getPaymentMethod());
        return savedOrder;
    }

    /**
     * NGHIỆP VỤ CỐT LÕI 3: Cập nhật trạng thái đơn hàng theo máy trạng thái hợp lệ.
     * - Nếu chuyển sang CANCELLED: tự động hoàn trả tồn kho & hoàn tiền hóa đơn (nếu đã thanh toán).
     * - Nếu chuyển sang COMPLETED: tự động đánh dấu hóa đơn đã thanh toán (nếu chưa thanh toán).
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        OrderStatus currentStatus = order.getStatus();

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new InvalidOrderStatusException(
                    String.format("Không thể chuyển trạng thái đơn hàng %s từ '%s' sang '%s'.",
                            order.getOrderCode(),
                            currentStatus.getDisplayName(),
                            newStatus != null ? newStatus.getDisplayName() : "NULL")
            );
        }

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        if (newStatus == OrderStatus.CANCELLED) {
            // Hoàn trả số lượng tồn kho cho tất cả sản phẩm trong đơn hàng
            for (OrderDetail detail : order.getOrderDetails()) {
                productService.restoreStock(detail.getProduct().getId(), detail.getQuantity());
            }
            invoiceService.refundIfPaid(updatedOrder);
        } else if (newStatus == OrderStatus.COMPLETED) {
            // Đảm bảo có hóa đơn và tự động ghi nhận đã thanh toán khi giao hàng hoàn tất
            Invoice invoice = invoiceService.findByOrderId(updatedOrder.getId())
                    .orElseGet(() -> invoiceService.createInvoiceForOrder(updatedOrder, PaymentMethod.CASH));
            if (invoice.getPaymentStatus() == PaymentStatus.UNPAID) {
                invoiceService.markAsPaid(invoice.getId(), invoice.getPaymentMethod());
            }
        }

        return updatedOrder;
    }

    private Customer resolveOrCreateCustomer(CheckoutRequest request, User currentUser) {
        if (request.getCustomerId() != null) {
            return customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
        }
        return customerRepository.findByPhone(request.getCustomerPhone())
                .map(existing -> {
                    existing.setFullName(request.getCustomerName());
                    if (request.getCustomerEmail() != null && !request.getCustomerEmail().isBlank()) {
                        existing.setEmail(request.getCustomerEmail());
                    }
                    existing.setAddress(request.getShippingAddress());
                    if (existing.getUser() == null && currentUser != null
                            && customerRepository.findByUserUsername(currentUser.getUsername()).isEmpty()) {
                        existing.setUser(currentUser);
                    }
                    return customerRepository.save(existing);
                })
                .orElseGet(() -> customerRepository.save(Customer.builder()
                        .fullName(request.getCustomerName())
                        .phone(request.getCustomerPhone())
                        .email(request.getCustomerEmail())
                        .address(request.getShippingAddress())
                        .user(currentUser != null && customerRepository.findByUserUsername(currentUser.getUsername()).isEmpty()
                                ? currentUser : null)
                        .build()));
    }

    private String generateOrderCode() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomPart = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "DH-" + datePart + "-" + randomPart;
    }
}
