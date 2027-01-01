package com.example.bankapp.controller;

import com.example.bankapp.model.Account;
import com.example.bankapp.service.AccountService;
import com.example.bankapp.service.InvoiceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class InvoiceController {

    private final AccountService accountService;
    private final InvoiceService invoiceService;

    public InvoiceController(AccountService accountService, InvoiceService invoiceService) {
        this.accountService = accountService;
        this.invoiceService = invoiceService;
    }

    @GetMapping("/invoices")
    public String invoices(Model model) {
        return showInvoices(model);
    }

    @PostMapping("/invoices")
    public String createInvoice(@RequestParam String clientName,
                                @RequestParam String description,
                                @RequestParam BigDecimal amount,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate invoiceDate,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                                Model model) {
        Account account = currentAccount();
        try {
            invoiceService.createInvoice(account, clientName, description, amount, invoiceDate, dueDate);
            return "redirect:/invoices";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            String view = showInvoices(model, account);
            model.addAttribute("clientName", clientName);
            model.addAttribute("description", description);
            model.addAttribute("amount", amount);
            model.addAttribute("invoiceDate", invoiceDate);
            model.addAttribute("dueDate", dueDate);
            return view;
        }
    }

    @PostMapping("/invoices/{id}/mark-paid")
    public String markPaid(@PathVariable Long id, Model model) {
        Account account = currentAccount();
        try {
            invoiceService.markPaid(account, id);
            return "redirect:/invoices";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return showInvoices(model, account);
        }
    }

    private String showInvoices(Model model) {
        return showInvoices(model, currentAccount());
    }

    private String showInvoices(Model model, Account account) {
        model.addAttribute("invoices", invoiceService.getInvoices(account));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("invoiceDate", LocalDate.now());
        return "invoices";
    }

    private Account currentAccount() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return accountService.findAccountByUsername(username);
    }
}
