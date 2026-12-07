package com.financial.payment;

public record PaymentAuthorizationResponse(
        String authorizationId,
        String status) {
}
