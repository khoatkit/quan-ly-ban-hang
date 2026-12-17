package com.hutech.sales.service;

import com.hutech.sales.dto.CheckoutRequest;
import com.hutech.sales.exception.InvalidOrderStatusException;
import com.hutech.sales.model.*;
import com.hutech.sales.repository.CustomerRepository;
import com.hutech.sales.repository.OrderRepository;
import com.hutech.sales.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductService productService;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("Tạo đơn hàng từ giỏ hàng: kiểm tra kho, trừ kho, tính đúng tổng tiền và phát hành hóa đơn")
    void createOrderFromCart_shouldCalculateTotalsAndCreateInvoice() {
        Product p1 = Product.builder().id(1L).sku("PK-001").name("Chuột MX Master 3S")
                .price(new BigDecimal("2000000")).stockQuantity(10).active(true).build();
        Product p2 = Product.builder().id(2L).sku("PK-002").name("Bàn phím Keychron")
                .price(new BigDecimal("2500000")).stockQuantity(5).active(true).build();

        List<CartItem> cartItems = List.of(
                CartItem.builder().productId(1L).productName(p1.getName()).price(p1.getPrice()).quantity(2).build(),
                CartItem.builder().productId(2L).productName(p2.getName()).price(p2.getPrice()).quantity(1).build()
        );

        Customer customer = Customer.builder().id(1L).fullName("Nguyễn Văn An")
                .phone("0909123456").address("TP.HCM").build();

        CheckoutRequest request = new CheckoutRequest();
        request.setCustomerId(1L);
        request.setCustomerName("Nguyễn Văn An");
        request.setCustomerPhone("0909123456");
        request.setShippingAddress("TP.HCM");
        request.setDiscountAmount(new BigDecimal("500000"));
        request.setPaymentMethod(PaymentMethod.BANK_TRANSFER);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productService.findById(1L)).thenReturn(p1);
        when(productService.findById(2L)).thenReturn(p2);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        Order result = orderService.createOrderFromCart(cartItems, request, null);

        // 2 * 2,000,000 + 1 * 2,500,000 = 6,500,000; giảm 500,000 => 6,000,000
        assertThat(result.getSubtotal()).isEqualByComparingTo("6500000");
        assertThat(result.getTotalAmount()).isEqualByComparingTo("6000000");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);

        verify(productService).decreaseStock(1L, 2);
        verify(productService).decreaseStock(2L, 1);
        verify(invoiceService).createInvoiceForOrder(result, PaymentMethod.BANK_TRANSFER);
    }

    @Test
    @DisplayName("Hủy đơn hàng đang chờ xác nhận phải tự động hoàn trả tồn kho")
    void updateOrderStatus_toCancelled_shouldRestoreStock() {
        Product p1 = Product.builder().id(1L).name("Laptop").price(new BigDecimal("20000000")).stockQuantity(5).build();
        Order order = Order.builder().id(10L).orderCode("DH-TEST-01").status(OrderStatus.PENDING).build();
        OrderDetail detail = OrderDetail.builder().product(p1).quantity(2).unitPrice(p1.getPrice())
                .lineTotal(new BigDecimal("40000000")).build();
        order.addOrderDetail(detail);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateOrderStatus(10L, OrderStatus.CANCELLED);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(productService).restoreStock(1L, 2);
        verify(invoiceService).refundIfPaid(updated);
    }

    @Test
    @DisplayName("Chuyển trạng thái không hợp lệ (COMPLETED -> PENDING) phải ném InvalidOrderStatusException")
    void updateOrderStatus_invalidTransition_shouldThrowException() {
        Order completedOrder = Order.builder()
                .id(11L).orderCode("DH-TEST-02").status(OrderStatus.COMPLETED).build();
        when(orderRepository.findById(11L)).thenReturn(Optional.of(completedOrder));

        assertThatThrownBy(() -> orderService.updateOrderStatus(11L, OrderStatus.PENDING))
                .isInstanceOf(InvalidOrderStatusException.class);
    }
}
