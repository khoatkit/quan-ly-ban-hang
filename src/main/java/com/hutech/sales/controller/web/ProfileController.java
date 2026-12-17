package com.hutech.sales.controller.web;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.model.Customer;
import com.hutech.sales.model.User;
import com.hutech.sales.repository.UserRepository;
import com.hutech.sales.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Trang Hồ sơ cá nhân & địa chỉ giao hàng mặc định của khách hàng đã đăng nhập (/profile).
 */
@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final CustomerService customerService;
    private final UserRepository userRepository;

    @GetMapping
    public String viewProfile(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        Customer customer = customerService.findByUsername(username)
                .orElseGet(() -> Customer.builder()
                        .fullName(user != null ? user.getFullName() : username)
                        .email(user != null ? user.getEmail() : "")
                        .build());
        model.addAttribute("user", user);
        model.addAttribute("customer", customer);
        return "store/profile";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("customer") Customer formCustomer,
                                BindingResult result,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            return "store/profile";
        }
        try {
            Customer target = customerService.findByUsername(username)
                    .orElseGet(() -> Customer.builder().user(user).build());
            target.setFullName(formCustomer.getFullName());
            target.setPhone(formCustomer.getPhone());
            target.setEmail(formCustomer.getEmail());
            target.setAddress(formCustomer.getAddress());
            customerService.save(target);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin cá nhân thành công!");
            return "redirect:/profile";
        } catch (BusinessException ex) {
            model.addAttribute("user", user);
            model.addAttribute("errorMessage", ex.getMessage());
            return "store/profile";
        }
    }
}
