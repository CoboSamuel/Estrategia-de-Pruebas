package com.financial.demo;

import java.math.BigDecimal;

public record CommissionDemoResponse(
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal commission,
        String tier) {
}
