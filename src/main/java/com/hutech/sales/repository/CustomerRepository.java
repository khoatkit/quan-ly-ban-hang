package com.hutech.sales.repository;

import com.hutech.sales.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByPhone(String phone);
    Optional<Customer> findByUserUsername(String username);
    Page<Customer> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name, String phone, Pageable pageable);
}
