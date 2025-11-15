package com.github.kfedor.xpayment.adapter.health.model;

import java.time.Instant;
import java.util.Map;

public record ComponentHealth(
        String componentName,
        Status status,
        Map<String, Object> details,
        Instant checkedAt
) {
}
