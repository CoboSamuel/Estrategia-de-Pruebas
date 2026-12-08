package com.financial.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financial.transaction.TransactionStatus;

public record TransactionDemoRequest(
        String reference,
        BigDecimal amount,
        LocalDateTime transactionDate,
        TransactionStatus status) {
}
