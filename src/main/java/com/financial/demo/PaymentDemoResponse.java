package com.financial.demo;

public record PaymentDemoResponse(
        boolean simulated,
        String authorizationId,
        String status,
        String message) {
}
