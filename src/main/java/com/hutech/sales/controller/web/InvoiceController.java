package com.hutech.sales.controller.web;

import com.hutech.sales.exception.ResourceNotFoundException;
import com.hutech.sales.model.Invoice;
import com.hutech.sales.service.InvoiceService;
import com.hutech.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final OrderService orderService;

    @GetMapping("/{id}")
    public String invoiceDetail(@PathVariable Long id, Authentication authentication,
                                Model model, RedirectAttributes redirectAttributes) {
        Invoice invoice;
        try {
            invoice = invoiceService.findById(id);
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/orders";
        }
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (!isAdmin && !orderService.isOwnedBy(invoice.getOrder(), authentication.getName())) {
            return "redirect:/error/403";
        }
        model.addAttribute("invoice", invoice);
        return "invoices/detail";
    }
}
