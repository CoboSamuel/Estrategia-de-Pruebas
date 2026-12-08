package com.financial.demo;

public record SmokeCheckResponse(
        String name,
        boolean passed,
        String detail) {
}
