package com.financial.demo;

import java.util.List;

public record SmokeDemoResponse(
        boolean passed,
        int total,
        int passedCount,
        List<SmokeCheckResponse> checks) {
}
