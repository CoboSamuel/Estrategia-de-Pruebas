package com.financial.demo;

import java.math.BigDecimal;

public record PaymentDemoRequest(
        String transactionId,
        BigDecimal amount,
        String currency,
        String outcome) {
}
