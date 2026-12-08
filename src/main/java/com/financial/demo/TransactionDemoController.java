package com.financial.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.financial.transaction.Transaction;
import com.financial.transaction.TransactionRepository;

@RestController
@RequestMapping("/api/demo/transactions")
public class TransactionDemoController {

    private final TransactionRepository repository;

    TransactionDemoController(TransactionRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    ResponseEntity<TransactionDemoResponse> create(@RequestBody TransactionDemoRequest request) {
        validate(request);
        Transaction saved = repository.save(new Transaction(
                request.amount(),
                request.transactionDate(),
                request.status(),
                request.reference().trim()));
        return ResponseEntity.status(201).body(TransactionDemoResponse.from(saved));
    }

    @GetMapping
    List<TransactionDemoResponse> findByRange(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from no puede ser posterior a to");
        }
        return repository.findByTransactionDateBetweenInclusive(from, to).stream()
                .map(TransactionDemoResponse::from)
                .toList();
    }

    private void validate(TransactionDemoRequest request) {
        Objects.requireNonNull(request, "El cuerpo de transacción es obligatorio");
        if (request.reference() == null || request.reference().isBlank()) {
            throw new IllegalArgumentException("reference es obligatorio");
        }
        if (request.amount() == null || request.amount().signum() < 0) {
            throw new IllegalArgumentException("amount debe ser cero o positivo");
        }
        Objects.requireNonNull(request.transactionDate(), "transactionDate es obligatorio");
        Objects.requireNonNull(request.status(), "status es obligatorio");
    }
}
