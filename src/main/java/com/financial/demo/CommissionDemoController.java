package com.financial.demo;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financial.commission.CommissionRatePolicy;
import com.financial.commission.CommissionService;

@RestController
@RequestMapping("/api/demo/commission")
public class CommissionDemoController {

    private static final BigDecimal FIRST_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal SECOND_LIMIT = new BigDecimal("5000.00");

    private final CommissionService commissionService;
    private final CommissionRatePolicy ratePolicy;

    CommissionDemoController(CommissionService commissionService, CommissionRatePolicy ratePolicy) {
        this.commissionService = commissionService;
        this.ratePolicy = ratePolicy;
    }

    @PostMapping
    CommissionDemoResponse calculate(@RequestBody CommissionDemoRequest request) {
        Objects.requireNonNull(request, "El cuerpo de comisión es obligatorio");
        BigDecimal amount = Objects.requireNonNull(request.amount(), "amount es obligatorio");
        BigDecimal rate = ratePolicy.rateFor(amount);
        BigDecimal commission = commissionService.calcular(amount);
        return new CommissionDemoResponse(amount, rate, commission, tierFor(amount));
    }

    private String tierFor(BigDecimal amount) {
        if (amount.compareTo(FIRST_LIMIT) <= 0) {
            return "FIRST";
        }
        if (amount.compareTo(SECOND_LIMIT) <= 0) {
            return "SECOND";
        }
        return "THIRD";
    }
}
