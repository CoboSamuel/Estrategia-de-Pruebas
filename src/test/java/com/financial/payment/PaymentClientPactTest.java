package com.financial.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;

@PactConsumerTest
class PaymentClientPactTest {

    @Pact(provider = "payments-provider", consumer = "financial-testing-lab-consumer")
    public V4Pact approvedPayment(PactBuilder builder) {
        return builder.usingLegacyDsl()
                .given("the payment provider is available")
                .uponReceiving("an approved payment authorization")
                .path("/payments/authorize")
                .method("POST")
                .headers("Content-Type", "application/json")
                .body(paymentRequest("TX-APPROVED"))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(paymentResponse("AUTH-APPROVED", "APPROVED"))
                .toPact(V4Pact.class);
    }

    @Pact(provider = "payments-provider", consumer = "financial-testing-lab-consumer")
    public V4Pact declinedPayment(PactBuilder builder) {
        return builder.usingLegacyDsl()
                .given("the payment provider declines the transaction")
                .uponReceiving("a declined payment authorization")
                .path("/payments/authorize")
                .method("POST")
                .headers("Content-Type", "application/json")
                .body(paymentRequest("TX-DECLINED"))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(paymentResponse("AUTH-DECLINED", "DECLINED"))
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(providerName = "payments-provider", pactMethod = "approvedPayment")
    void autorizar_pago_aprobado_con_pact(MockServer mockServer) {
        PaymentAuthorizationResponse response = new HttpPaymentClient(mockServer.getUrl())
                .authorize(request("TX-APPROVED"));

        assertThat(response.authorizationId()).isEqualTo("AUTH-APPROVED");
        assertThat(response.status()).isEqualTo("APPROVED");
    }

    @Test
    @PactTestFor(providerName = "payments-provider", pactMethod = "declinedPayment")
    void autorizar_pago_rechazado_con_pact(MockServer mockServer) {
        PaymentAuthorizationResponse response = new HttpPaymentClient(mockServer.getUrl())
                .authorize(request("TX-DECLINED"));

        assertThat(response.authorizationId()).isEqualTo("AUTH-DECLINED");
        assertThat(response.status()).isEqualTo("DECLINED");
    }

    private PaymentAuthorizationRequest request(String transactionId) {
        return new PaymentAuthorizationRequest(transactionId, new BigDecimal("100.00"), "USD");
    }

    private PactDslJsonBody paymentRequest(String transactionId) {
        return new PactDslJsonBody()
                .stringValue("transactionId", transactionId)
                .decimalType("amount", new BigDecimal("100.00"))
                .stringValue("currency", "USD");
    }

    private PactDslJsonBody paymentResponse(String authorizationId, String status) {
        return new PactDslJsonBody()
                .stringValue("authorizationId", authorizationId)
                .stringValue("status", status);
    }
}
