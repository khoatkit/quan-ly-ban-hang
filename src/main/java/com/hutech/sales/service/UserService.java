package com.hutech.sales.service;

import com.hutech.sales.dto.RegisterRequest;
import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.model.Customer;
import com.hutech.sales.model.Role;
import com.hutech.sales.model.User;
import com.hutech.sales.repository.CustomerRepository;
import com.hutech.sales.repository.RoleRepository;
import com.hutech.sales.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerCustomerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Tên đăng nhập '" + request.getUsername() + "' đã tồn tại.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email '" + request.getEmail() + "' đã được sử dụng.");
        }
        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new BusinessException("Số điện thoại '" + request.getPhone() + "' đã tồn tại trong hệ thống.");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        User user = User.builder()
                .username(request.getUsername().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim())
                .enabled(true)
                .roles(Set.of(userRole))
                .build();
        User savedUser = userRepository.save(user);

        Customer customer = Customer.builder()
                .fullName(request.getFullName().trim())
                .phone(request.getPhone().trim())
                .email(request.getEmail().trim())
                .address(request.getAddress().trim())
                .user(savedUser)
                .build();
        customerRepository.save(customer);

        return savedUser;
    }
}
