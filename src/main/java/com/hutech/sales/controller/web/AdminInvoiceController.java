package com.hutech.sales.controller.web;

import com.hutech.sales.exception.BusinessException;
import com.hutech.sales.model.Invoice;
import com.hutech.sales.model.PaymentMethod;
import com.hutech.sales.model.PaymentStatus;
import com.hutech.sales.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/invoices")
@RequiredArgsConstructor
public class AdminInvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public String listInvoices(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Invoice> invoicePage = invoiceService.findInvoices(
                status, PageRequest.of(Math.max(page, 0), 10, Sort.by("issuedDate").descending()));
        model.addAttribute("invoicePage", invoicePage);
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/invoices/list";
    }

    @GetMapping("/{id}")
    public String invoiceDetail(@PathVariable Long id, Model model) {
        model.addAttribute("invoice", invoiceService.findById(id));
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "admin/invoices/detail";
    }

    @PostMapping("/{id}/pay")
    public String markInvoicePaid(
            @PathVariable Long id,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            RedirectAttributes redirectAttributes) {
        try {
            Invoice paid = invoiceService.markAsPaid(id, paymentMethod);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Hóa đơn " + paid.getInvoiceNumber() + " đã được xác nhận thanh toán!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/invoices/" + id;
    }
}
