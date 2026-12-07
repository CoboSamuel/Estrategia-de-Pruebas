package com.financial.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class CommissionService {

    private final CommissionRatePolicy ratePolicy;

    public CommissionService(CommissionRatePolicy ratePolicy) {
        this.ratePolicy = Objects.requireNonNull(ratePolicy, "ratePolicy no puede ser null");
    }

    public BigDecimal calcular(BigDecimal monto) {
        Objects.requireNonNull(monto, "monto no puede ser null");
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("monto no puede ser negativo");
        }

        BigDecimal rate = ratePolicy.rateFor(monto);
        return monto.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
