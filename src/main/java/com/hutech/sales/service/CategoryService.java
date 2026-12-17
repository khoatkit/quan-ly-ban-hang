package com.hutech.sales.service;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Category;
import com.hutech.sales.repository.CategoryRepository;
import com.hutech.sales.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục có ID = " + id));
    }

    @Transactional
    public Category save(Category category) {
        String trimmedName = category.getName().trim();
        category.setName(trimmedName);
        categoryRepository.findByNameIgnoreCase(trimmedName).ifPresent(existing -> {
            if (category.getId() == null || !existing.getId().equals(category.getId())) {
                throw new BusinessException("Tên danh mục '" + trimmedName + "' đã tồn tại.");
            }
        });
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteById(Long id) {
        Category category = findById(id);
        long productCount = productRepository.countByCategoryId(id);
        if (productCount > 0) {
            throw new BusinessException("Không thể xóa danh mục '" + category.getName()
                    + "' vì đang có " + productCount + " sản phẩm thuộc danh mục này.");
        }
        categoryRepository.delete(category);
    }
}
