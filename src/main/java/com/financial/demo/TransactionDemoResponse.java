package com.financial.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financial.transaction.Transaction;
import com.financial.transaction.TransactionStatus;

public record TransactionDemoResponse(
        Long id,
        String reference,
        BigDecimal amount,
        LocalDateTime transactionDate,
        TransactionStatus status) {

    static TransactionDemoResponse from(Transaction transaction) {
        return new TransactionDemoResponse(
                transaction.getId(),
                transaction.getReference(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getStatus());
    }
}
