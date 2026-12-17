package com.hutech.sales.controller.web;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.model.Customer;
import com.hutech.sales.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public String listCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Customer> customerPage = customerService.searchCustomers(
                keyword, PageRequest.of(Math.max(page, 0), 10, Sort.by("id").descending()));
        model.addAttribute("customerPage", customerPage);
        model.addAttribute("keyword", keyword);
        return "admin/customers/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("pageTitle", "Thêm khách hàng mới");
        return "admin/customers/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("pageTitle", "Cập nhật thông tin khách hàng");
        return "admin/customers/form";
    }

    @PostMapping("/save")
    public String saveCustomer(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", customer.getId() == null ? "Thêm khách hàng mới" : "Cập nhật thông tin khách hàng");
            return "admin/customers/form";
        }
        try {
            customerService.save(customer);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu thông tin khách hàng thành công!");
            return "redirect:/admin/customers";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", customer.getId() == null ? "Thêm khách hàng mới" : "Cập nhật thông tin khách hàng");
            return "admin/customers/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khách hàng.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Không thể xóa khách hàng đã có đơn hàng phát sinh trong hệ thống.");
        }
        return "redirect:/admin/customers";
    }
}
