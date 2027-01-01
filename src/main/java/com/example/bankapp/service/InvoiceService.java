package com.example.bankapp.service;

import com.example.bankapp.model.Account;
import com.example.bankapp.model.Invoice;
import com.example.bankapp.model.InvoiceStatus;
import com.example.bankapp.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoices(Account account) {
        return invoiceRepository.findByAccountIdOrderByDueDateAscIdAsc(account.getId());
    }

    @Transactional
    public Invoice createInvoice(Account account, String clientName, String description,
                                 BigDecimal amount, LocalDate invoiceDate, LocalDate dueDate) {
        String normalizedClientName = requireText(clientName, "Client name", 120);
        String normalizedDescription = requireText(description, "Description", 255);
        BigDecimal normalizedAmount = validateAmount(amount);

        if (invoiceDate == null || dueDate == null) {
            throw new IllegalArgumentException("Invoice and due dates are required");
        }
        if (dueDate.isBefore(invoiceDate)) {
            throw new IllegalArgumentException("Due date must be on or after the invoice date");
        }

        return invoiceRepository.save(new Invoice(normalizedClientName, normalizedDescription,
                normalizedAmount, invoiceDate, dueDate, account));
    }

    @Transactional
    public void markPaid(Account account, Long invoiceId) {
        Invoice invoice = invoiceRepository.findByIdAndAccountId(invoiceId, account.getId())
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalArgumentException("Invoice is already marked as paid");
        }
        invoice.setStatus(InvoiceStatus.PAID);
    }

    private String requireText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(label + " must be " + maxLength + " characters or fewer");
        }
        return trimmed;
    }

    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        try {
            BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.UNNECESSARY);
            if (normalizedAmount.precision() > 12) {
                throw new IllegalArgumentException("Amount must be less than $10,000,000,000.00");
            }
            return normalizedAmount;
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Amount can have no more than two decimal places", e);
        }
    }
}
