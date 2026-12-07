package com.financial.commission;

import java.math.BigDecimal;
import java.util.Objects;

public final class TieredCommissionRatePolicy implements CommissionRatePolicy {

    private static final BigDecimal FIRST_TIER_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal SECOND_TIER_LIMIT = new BigDecimal("5000.00");
    private static final BigDecimal FIRST_TIER_RATE = new BigDecimal("0.01");
    private static final BigDecimal SECOND_TIER_RATE = new BigDecimal("0.008");
    private static final BigDecimal THIRD_TIER_RATE = new BigDecimal("0.005");

    @Override
    public BigDecimal rateFor(BigDecimal monto) {
        Objects.requireNonNull(monto, "monto no puede ser null");
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("monto no puede ser negativo");
        }

        if (monto.compareTo(FIRST_TIER_LIMIT) <= 0) {
            return FIRST_TIER_RATE;
        }
        if (monto.compareTo(SECOND_TIER_LIMIT) <= 0) {
            return SECOND_TIER_RATE;
        }
        return THIRD_TIER_RATE;
    }
}
