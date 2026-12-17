package com.hutech.sales.service;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Customer;
import com.hutech.sales.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Page<Customer> searchCustomers(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            String term = keyword.trim();
            return customerRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(term, term, pageable);
        }
        return customerRepository.findAll(pageable);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có ID = " + id));
    }

    public Optional<Customer> findByUsername(String username) {
        return customerRepository.findByUserUsername(username);
    }

    public Optional<Customer> findByPhone(String phone) {
        return customerRepository.findByPhone(phone);
    }

    @Transactional
    public Customer save(Customer customer) {
        customerRepository.findByPhone(customer.getPhone()).ifPresent(existing -> {
            if (customer.getId() == null || !existing.getId().equals(customer.getId())) {
                throw new BusinessException("Số điện thoại '" + customer.getPhone() + "' đã được đăng ký cho khách hàng khác.");
            }
        });
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteById(Long id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }
}
