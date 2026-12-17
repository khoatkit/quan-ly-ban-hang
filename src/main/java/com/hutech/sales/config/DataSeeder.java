package com.hutech.sales.config;

import com.hutech.sales.model.*;
import com.hutech.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Khởi tạo dữ liệu mẫu tự động khi chạy ứng dụng lần đầu (Bài 5 & Bài 6).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        // 1. Seed Roles
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        // 2. Seed Users
        User admin = userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(
                User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("Quản trị viên Hệ thống")
                        .email("admin@hutech.edu.vn")
                        .enabled(true)
                        .roles(Set.of(adminRole, userRole))
                        .build()
        ));

        User customerUser = userRepository.findByUsername("user").orElseGet(() -> userRepository.save(
                User.builder()
                        .username("user")
                        .password(passwordEncoder.encode("user123"))
                        .fullName("Nguyễn Văn An")
                        .email("an.nguyen@gmail.com")
                        .enabled(true)
                        .roles(Set.of(userRole))
                        .build()
        ));

        // 3. Seed Categories & Products
        if (categoryRepository.count() == 0) {
            Category laptop = categoryRepository.save(Category.builder()
                    .name("Laptop").description("Máy tính xách tay học tập, văn phòng và đồ họa").build());
            Category phone = categoryRepository.save(Category.builder()
                    .name("Điện thoại").description("Smartphone chính hãng bảo hành 12 tháng").build());
            Category accessory = categoryRepository.save(Category.builder()
                    .name("Phụ kiện").description("Chuột, bàn phím cơ, tai nghe và thiết bị ngoại vi").build());
            Category monitor = categoryRepository.save(Category.builder()
                    .name("Màn hình").description("Màn hình IPS, 2K/4K cho lập trình và thiết kế").build());

            List<Product> products = List.of(
                Product.builder()
                            .sku("LP-001")
                            .imageUrl("https://placehold.co/800x800?text=MacBook+Air+M3+13+16GB/256GB")
                            .name("MacBook Air M3 13 inch 16GB/256GB")
                            .price(new BigDecimal("27990000"))
                            .stockQuantity(12)
                            .description("Chip Apple M3, RAM 16GB, SSD 256GB, mỏng nhẹ pin 18 giờ.")
                            .category(laptop).build(),
                    Product.builder()
                            .sku("LP-002")
                            .imageUrl("https://placehold.co/800x800?text=Dell+XPS+13+9340+Core+Ultra+7")
                            .name("Dell XPS 13 9340 Intel Core Ultra 7")
                            .price(new BigDecimal("35490000"))
                            .stockQuantity(5)
                            .description("Màn hình InfinityEdge FHD+, vỏ nhôm nguyên khối cao cấp.")
                            .category(laptop).build(),
                    Product.builder()
                            .sku("LP-003")
                            .imageUrl("https://placehold.co/800x800?text=ASUS+ROG+Strix+G16+RTX+4060")
                            .name("ASUS ROG Strix G16 RTX 4060")
                            .price(new BigDecimal("32990000"))
                            .stockQuantity(4)
                            .description("Intel Core i7-13650HX, RTX 4060 8GB, màn hình 165Hz.")
                            .category(laptop).build(),
                    Product.builder()
                            .sku("DT-001")
                            .imageUrl("https://placehold.co/800x800?text=iPhone+16+Pro+256GB+Titan+Sa+Mac")     
                            .name("iPhone 16 Pro 256GB Titan Sa Mạc")
                            .price(new BigDecimal("31990000"))
                            .stockQuantity(18)
                            .description("Chip A18 Pro, camera 48MP Fusion, khung Titan bền bỉ.")
                            .category(phone).build(),
                    Product.builder()
                            .sku("DT-002")
                            .imageUrl("https://placehold.co/800x800?text=Samsung+Galaxy+S24+Ultra+256GB")       
                            .name("Samsung Galaxy S24 Ultra 256GB")
                            .price(new BigDecimal("26990000"))
                            .stockQuantity(9)
                            .description("Tích hợp bút S-Pen, Galaxy AI, camera zoom quang 5x.")
                            .category(phone).build(),
                    Product.builder()
                            .sku("DT-003")
                            .imageUrl("https://placehold.co/800x800?text=Xiaomi+14T+Pro+12GB/512GB")
                            .name("Xiaomi 14T Pro 12GB/512GB")
                            .price(new BigDecimal("16990000"))
                            .stockQuantity(15)
                            .description("Ống kính Leica, sạc nhanh 120W, màn hình AMOLED 144Hz.")
                            .category(phone).build(),
                    Product.builder()
                            .sku("PK-001")
                            .imageUrl("https://placehold.co/800x800?text=Logitech+MX+Master+3S")
                            .name("Chuột không dây Logitech MX Master 3S")
                            .price(new BigDecimal("2390000"))
                            .stockQuantity(25)
                            .description("Cảm biến 8000 DPI, cuộn MagSpeed siêu êm, kết nối 3 thiết bị.")
                            .category(accessory).build(),
                    Product.builder()
                            .sku("PK-002")
                            .imageUrl("https://placehold.co/800x800?text=Keychron+K2+Pro+QMK/VIA")
                            .name("Bàn phím cơ Keychron K2 Pro QMK/VIA")
                            .price(new BigDecimal("2650000"))
                            .stockQuantity(3)
                            .description("Layout 75%, Hot-swap, keycap PBT Double-shot, hỗ trợ Mac/Win.")
                            .category(accessory).build(),
                    Product.builder()
                            .sku("PK-003")
                            .imageUrl("https://placehold.co/800x800?text=Sony+WH-1000XM5")
                            .name("Tai nghe chống ồn Sony WH-1000XM5")
                            .price(new BigDecimal("7490000"))
                            .stockQuantity(10)
                            .description("Chống ồn chủ động hàng đầu, pin 30 giờ, hỗ trợ LDAC.")
                            .category(accessory).build(),
                    Product.builder()
                            .sku("MH-001")
                            .imageUrl("https://placehold.co/800x800?text=Màn+hình+Dell+UltraSharp+U2724D+27+inch+2K")
                            .name("Màn hình Dell UltraSharp U2724D 27 inch 2K")
                            .price(new BigDecimal("9890000"))
                            .stockQuantity(7)
                            .description("Tấm nền IPS Black 120Hz, 98% DCI-P3, bảo vệ mắt ComfortView Plus.")
                            .category(monitor).build(),
                    Product.builder()
                            .sku("MH-002")
                            .imageUrl("https://placehold.co/800x800?text=Màn+hình+LG+UltraGear+27GS75Q+180Hz")
                            .name("Màn hình LG UltraGear 27GS75Q 180Hz")
                            .price(new BigDecimal("6490000"))
                            .stockQuantity(2)
                            .description("Tần số quét 180Hz, phản hồi 1ms GtG, hỗ trợ G-Sync/FreeSync.")
                            .category(monitor).build(),
                    Product.builder()
                            .sku("PK-004")
                            .imageUrl("https://placehold.co/800x800?text=Ổ+cứng+SSD+di+động+Samsung+T7+Shield+1TB")
                            .name("Ổ cứng SSD di động Samsung T7 Shield 1TB")
                            .price(new BigDecimal("2890000"))
                            .stockQuantity(0)
                            .description("Chuẩn USB 3.2 Gen 2 tốc độ 1050MB/s, chống nước bụi IP65 (Hết hàng mẫu).")
                            .category(accessory).build()
            );
            productRepository.saveAll(products);
        }

        // 4. Seed Customers
        Customer cus1 = customerRepository.findByPhone("0909123456").orElseGet(() -> customerRepository.save(
                Customer.builder()
                        .fullName("Nguyễn Văn An")
                        .phone("0909123456")
                        .email("an.nguyen@gmail.com")
                        .address("475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM")
                        .user(customerUser)
                        .build()
        ));

        Customer cus2 = customerRepository.findByPhone("0918765432").orElseGet(() -> customerRepository.save(
                Customer.builder()
                        .fullName("Trần Thị Bích Ngọc")
                        .phone("0918765432")
                        .email("ngoc.tran@gmail.com")
                        .address("10/80C Xa lộ Hà Nội, TP. Thủ Đức, TP.HCM")
                        .build()
        ));

        // 5. Seed Sample Orders & Invoices
        if (orderRepository.count() == 0) {
            Product p1 = productRepository.findBySkuIgnoreCase("PK-001").orElseThrow();
            Product p2 = productRepository.findBySkuIgnoreCase("MH-001").orElseThrow();

            Order order1 = Order.builder()
                    .orderCode("DH-20260101-1001")
                    .orderDate(LocalDateTime.now().minusDays(2))
                    .status(OrderStatus.COMPLETED)
                    .discountAmount(new BigDecimal("200000"))
                    .shippingAddress(cus1.getAddress())
                    .note("Giao giờ hành chính")
                    .customer(cus1)
                    .createdBy(admin)
                    .build();

            OrderDetail d1 = OrderDetail.builder().product(p1).quantity(2).unitPrice(p1.getPrice()).build();
            d1.calculateLineTotal();
            order1.addOrderDetail(d1);

            OrderDetail d2 = OrderDetail.builder().product(p2).quantity(1).unitPrice(p2.getPrice()).build();
            d2.calculateLineTotal();
            order1.addOrderDetail(d2);
            order1.recalculateTotals();
            order1 = orderRepository.save(order1);

            Invoice inv1 = Invoice.builder()
                    .invoiceNumber("HD-20260101-1001")
                    .issuedDate(LocalDateTime.now().minusDays(2))
                    .subtotal(order1.getSubtotal())
                    .discountAmount(order1.getDiscountAmount())
                    .taxRate(new BigDecimal("10.00"))
                    .paymentMethod(PaymentMethod.BANK_TRANSFER)
                    .paymentStatus(PaymentStatus.PAID)
                    .paidAt(LocalDateTime.now().minusDays(1))
                    .order(order1)
                    .build();
            inv1.calculateInvoiceAmounts();
            invoiceRepository.save(inv1);

            // Đơn hàng thứ 2 đang chờ xác nhận
            Product p3 = productRepository.findBySkuIgnoreCase("DT-002").orElseThrow();
            Order order2 = Order.builder()
                    .orderCode("DH-20260102-1002")
                    .orderDate(LocalDateTime.now().minusHours(5))
                    .status(OrderStatus.PENDING)
                    .discountAmount(BigDecimal.ZERO)
                    .shippingAddress(cus2.getAddress())
                    .note("Gọi điện trước khi giao")
                    .customer(cus2)
                    .createdBy(admin)
                    .build();
            OrderDetail d3 = OrderDetail.builder().product(p3).quantity(1).unitPrice(p3.getPrice()).build();
            d3.calculateLineTotal();
            order2.addOrderDetail(d3);
            order2.recalculateTotals();
            order2 = orderRepository.save(order2);

            Invoice inv2 = Invoice.builder()
                    .invoiceNumber("HD-20260102-1002")
                    .issuedDate(LocalDateTime.now().minusHours(5))
                    .subtotal(order2.getSubtotal())
                    .discountAmount(order2.getDiscountAmount())
                    .taxRate(new BigDecimal("10.00"))
                    .paymentMethod(PaymentMethod.CASH)
                    .paymentStatus(PaymentStatus.UNPAID)
                    .order(order2)
                    .build();
            inv2.calculateInvoiceAmounts();
            invoiceRepository.save(inv2);
        }

        log.info("DataSeeder hoàn tất khởi tạo dữ liệu mẫu (admin/admin123, user/user123).");
    }
}
