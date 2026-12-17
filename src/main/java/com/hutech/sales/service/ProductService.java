package com.hutech.sales.service;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.InsufficientStockException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Product;
import com.hutech.sales.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Value("${app.upload.dir:uploads/products}")
    private String uploadDir;

    /**
     * Tìm kiếm, lọc theo danh mục, sắp xếp và phân trang sản phẩm (Bài 7).
     */
    public Page<Product> searchProducts(String keyword, Long categoryId, Pageable pageable) {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null;

        if (hasKeyword && hasCategory) {
            return productRepository.findByActiveTrueAndCategoryIdAndNameContainingIgnoreCase(
                    categoryId, keyword.trim(), pageable);
        } else if (hasKeyword) {
            return productRepository.findByActiveTrueAndNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (hasCategory) {
            return productRepository.findByActiveTrueAndCategoryId(categoryId, pageable);
        }
        return productRepository.findByActiveTrue(pageable);
    }

    public List<Product> findAllActive() {
        return productRepository.findByActiveTrueOrderByNameAsc();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm có ID = " + id));
    }

    public List<Product> findLowStockProducts(int threshold) {
        return productRepository.findByActiveTrueAndStockQuantityLessThanEqualOrderByStockQuantityAsc(threshold);
    }

    @Transactional
    public Product saveProduct(Product product, MultipartFile imageFile) {
        // Kiểm tra trùng mã SKU khi tạo mới hoặc đổi SKU
        productRepository.findBySkuIgnoreCase(product.getSku()).ifPresent(existing -> {
            if (product.getId() == null || !existing.getId().equals(product.getId())) {
                throw new BusinessException("Mã SKU '" + product.getSku() + "' đã tồn tại trong hệ thống.");
            }
        });

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedUrl = storeProductImage(imageFile);
            product.setImageUrl(storedUrl);
        } else if (product.getId() != null) {
            // Giữ nguyên ảnh cũ nếu người dùng không tải ảnh mới khi chỉnh sửa
            Product existing = findById(product.getId());
            if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
                product.setImageUrl(existing.getImageUrl());
            }
        }

        return productRepository.save(product);
    }

    @Transactional
    public void softDelete(Long id) {
        Product product = findById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    /**
     * NGHIỆP VỤ CỐT LÕI 1: Kiểm tra tồn kho trước khi bán.
     */
    public void validateStockAvailability(Product product, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            throw new BusinessException("Số lượng đặt mua phải lớn hơn 0.");
        }
        if (!product.isActive()) {
            throw new BusinessException("Sản phẩm '" + product.getName() + "' hiện đã ngừng kinh doanh.");
        }
        int currentStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
        if (currentStock < requestedQuantity) {
            throw new InsufficientStockException(
                    String.format("Sản phẩm '%s' không đủ tồn kho (yêu cầu: %d, hiện còn: %d).",
                            product.getName(), requestedQuantity, currentStock)
            );
        }
    }

    /**
     * Trừ tồn kho khi tạo đơn hàng.
     */
    @Transactional
    public void decreaseStock(Long productId, int quantity) {
        Product product = findById(productId);
        validateStockAvailability(product, quantity);
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
    }

    /**
     * Hoàn trả tồn kho khi hủy đơn hàng.
     */
    @Transactional
    public void restoreStock(Long productId, int quantity) {
        Product product = findById(productId);
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }

    private String storeProductImage(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID() + extension;
            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/products/" + fileName;
        } catch (IOException ex) {
            throw new BusinessException("Không thể lưu hình ảnh sản phẩm: " + ex.getMessage());
        }
    }

    public List<Product> findRelatedProducts(Product product) {
        if (product == null || product.getCategory() == null) {
            return List.of();
        }
        return productRepository.findTop4ByActiveTrueAndCategoryIdAndIdNotOrderByIdDesc(
                product.getCategory().getId(), product.getId());
    }
}
