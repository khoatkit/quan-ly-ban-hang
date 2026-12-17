package com.hutech.sales.service;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.*;
import com.hutech.sales.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private static final BigDecimal DEFAULT_VAT_RATE = new BigDecimal("10.00");

    private final InvoiceRepository invoiceRepository;

    public Page<Invoice> findInvoices(PaymentStatus status, Pageable pageable) {
        if (status != null) {
            return invoiceRepository.findByPaymentStatus(status, pageable);
        }
        return invoiceRepository.findAll(pageable);
    }

    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn có ID = " + id));
    }

    public Optional<Invoice> findByOrderId(Long orderId) {
        return invoiceRepository.findByOrderId(orderId);
    }

    /**
     * Tự động phát hành hóa đơn cho đơn hàng (nếu chưa có).
     */
    @Transactional
    public Invoice createInvoiceForOrder(Order order, PaymentMethod paymentMethod) {
        Optional<Invoice> existing = invoiceRepository.findByOrderId(order.getId());
        if (existing.isPresent()) {
            return existing.get();
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Không thể xuất hóa đơn cho đơn hàng đã hủy.");
        }

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .issuedDate(LocalDateTime.now())
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .taxRate(DEFAULT_VAT_RATE)
                .paymentMethod(paymentMethod != null ? paymentMethod : PaymentMethod.CASH)
                .paymentStatus(PaymentStatus.UNPAID)
                .order(order)
                .build();
        invoice.calculateInvoiceAmounts();

        return invoiceRepository.save(invoice);
    }

    /**
     * Xác nhận thanh toán hóa đơn.
     */
    @Transactional
    public Invoice markAsPaid(Long invoiceId, PaymentMethod paymentMethod) {
        Invoice invoice = findById(invoiceId);
        if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Hóa đơn " + invoice.getInvoiceNumber() + " đã được thanh toán trước đó.");
        }
        if (invoice.getOrder().getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Không thể thanh toán hóa đơn của đơn hàng đã hủy.");
        }
        if (paymentMethod != null) {
            invoice.setPaymentMethod(paymentMethod);
        }
        invoice.setPaymentStatus(PaymentStatus.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        return invoiceRepository.save(invoice);
    }

    /**
     * Hoàn tiền hóa đơn khi đơn hàng bị hủy sau khi đã thanh toán.
     */
    @Transactional
    public void refundIfPaid(Order order) {
        invoiceRepository.findByOrderId(order.getId()).ifPresent(invoice -> {
            if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
                invoice.setPaymentStatus(PaymentStatus.REFUNDED);
                invoice.setNote("Hoàn tiền tự động do đơn hàng " + order.getOrderCode() + " bị hủy.");
                invoiceRepository.save(invoice);
            }
        });
    }

    private String generateInvoiceNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomPart = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "HD-" + datePart + "-" + randomPart;
    }
}
