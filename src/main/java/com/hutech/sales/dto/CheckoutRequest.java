package com.hutech.sales.dto;

import com.hutech.sales.model.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CheckoutRequest {

    private Long customerId;

    @NotBlank(message = "Họ tên người nhận không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải từ 2 đến 100 ký tự")
    private String customerName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại phải bắt đầu bằng 0 và gồm 10-11 chữ số")
    private String customerPhone;

    @Email(message = "Email không đúng định dạng")
    private String customerEmail;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String shippingAddress;

    @DecimalMin(value = "0", message = "Giảm giá không được âm")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String note;
}
