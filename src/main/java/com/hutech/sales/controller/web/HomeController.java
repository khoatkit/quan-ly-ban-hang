package com.hutech.sales.controller.web;

import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Product;
import com.hutech.sales.service.CategoryService;
import com.hutech.sales.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Trang chủ Cửa hàng và Trang chi tiết sản phẩm dành cho Khách hàng & Khách chưa đăng nhập.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping({"/", "/products"})
    public String storefront(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, sort);

        Page<Product> productPage = productService.searchProducts(keyword, categoryId, pageable);

        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        return "store/index";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Sản phẩm này hiện đã ngừng kinh doanh.");
        }
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", productService.findRelatedProducts(product));
        return "store/product-detail";
    }

    @GetMapping("/error/403")
    public String accessDenied() {
        return "error/403";
    }
}
