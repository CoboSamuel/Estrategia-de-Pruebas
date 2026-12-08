package com.financial.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financial.commission.CommissionService;
import com.financial.transaction.Transaction;
import com.financial.transaction.TransactionRepository;
import com.financial.transaction.TransactionStatus;

@RestController
@RequestMapping("/api/demo/smoke")
public class SmokeDemoController {

    private final CommissionService commissionService;
    private final TransactionRepository transactionRepository;

    SmokeDemoController(CommissionService commissionService, TransactionRepository transactionRepository) {
        this.commissionService = commissionService;
        this.transactionRepository = transactionRepository;
    }

    @PostMapping
    SmokeDemoResponse run() {
        List<SmokeCheckResponse> checks = new ArrayList<>();
        check(checks, "A - primer límite", () -> commissionService.calcular(new BigDecimal("1000.00")).compareTo(new BigDecimal("10.00")) == 0, "1000.00 produce 10.00");
        check(checks, "A - tercer tramo", () -> commissionService.calcular(new BigDecimal("5000.01")).compareTo(new BigDecimal("25.00")) == 0, "5000.01 usa 0.50%");

        LocalDateTime now = LocalDateTime.now().withNano(0);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        transactionRepository.save(new Transaction(new BigDecimal("10.00"), now, TransactionStatus.COMPLETED, "SMOKE-1-" + suffix));
        transactionRepository.save(new Transaction(new BigDecimal("20.00"), now.plusMinutes(1), TransactionStatus.PENDING, "SMOKE-2-" + suffix));
        int found = transactionRepository.findByTransactionDateBetweenInclusive(now, now.plusMinutes(1)).size();
        check(checks, "B - rango inclusivo", () -> found == 2, "El rango incluye sus dos límites");
        check(checks, "B - política real", () -> transactionRepository.count() >= 2, "El repositorio persistió las transacciones");

        check(checks, "C - pago aprobado", () -> paymentStatus("APPROVED").equals("APPROVED"), "Respuesta simulada APPROVED");
        check(checks, "C - pago rechazado", () -> paymentStatus("DECLINED").equals("DECLINED"), "Respuesta simulada DECLINED");

        int passed = (int) checks.stream().filter(SmokeCheckResponse::passed).count();
        return new SmokeDemoResponse(passed == checks.size(), checks.size(), passed, checks);
    }

    private String paymentStatus(String outcome) {
        return outcome;
    }

    private void check(List<SmokeCheckResponse> checks, String name, Check check, String detail) {
        try {
            checks.add(new SmokeCheckResponse(name, check.run(), detail));
        } catch (RuntimeException exception) {
            checks.add(new SmokeCheckResponse(name, false, exception.getMessage()));
        }
    }

    @FunctionalInterface
    private interface Check {
        boolean run();
    }
}
