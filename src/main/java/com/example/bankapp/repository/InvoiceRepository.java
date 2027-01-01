package com.example.bankapp.repository;

import com.example.bankapp.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByAccountIdOrderByDueDateAscIdAsc(Long accountId);

    Optional<Invoice> findByIdAndAccountId(Long id, Long accountId);
}
