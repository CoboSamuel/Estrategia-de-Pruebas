package com.financial.commission;

import java.math.BigDecimal;

@FunctionalInterface
public interface CommissionRatePolicy {

    BigDecimal rateFor(BigDecimal monto);
}
