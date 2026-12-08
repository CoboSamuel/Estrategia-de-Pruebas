package com.financial.demo;

import java.util.Locale;
import java.util.Objects;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/payment")
public class PaymentDemoController {

    @PostMapping
    PaymentDemoResponse simulate(@RequestBody PaymentDemoRequest request) {
        Objects.requireNonNull(request, "El cuerpo de pago es obligatorio");
        if (request.transactionId() == null || request.transactionId().isBlank()) {
            throw new IllegalArgumentException("transactionId es obligatorio");
        }
        if (request.amount() == null || request.amount().signum() < 0) {
            throw new IllegalArgumentException("amount debe ser cero o positivo");
        }
        if (request.currency() == null || request.currency().isBlank()) {
            throw new IllegalArgumentException("currency es obligatorio");
        }
        String outcome = Objects.requireNonNull(request.outcome(), "outcome es obligatorio")
                .trim().toUpperCase(Locale.ROOT);
        if (!outcome.equals("APPROVED") && !outcome.equals("DECLINED")) {
            throw new IllegalArgumentException("outcome debe ser APPROVED o DECLINED");
        }
        return new PaymentDemoResponse(
                true,
                "AUTH-DEMO-" + outcome,
                outcome,
                "Respuesta simulada del panel; no es Pact ni WireMock.");
    }
}
