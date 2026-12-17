package com.hutech.sales.dto;

import com.hutech.sales.model.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO cho Admin tạo đơn hàng trực tiếp tại quầy (chọn khách hàng + nhiều dòng sản phẩm).
 */
@Data
public class DirectOrderRequest {

    @NotNull(message = "Vui lòng chọn khách hàng")
    private Long customerId;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 255)
    private String shippingAddress;

    @DecimalMin(value = "0", message = "Giảm giá không được âm")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Size(max = 500)
    private String note;

    private List<OrderItemRequest> items = new ArrayList<>();

    @Data
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
    }
}
