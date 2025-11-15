package com.github.kfedor.xpayment.adapter.health.model;

import java.time.Instant;
import java.util.Map;

public record HealthSnapshot(
        String name,
        String version,
        Instant buildTime,
        StatusDetails statusDetails
) {
    public record StatusDetails(
            Status status,
            Instant checked,
            Map<String, ComponentHealth> components
    ) {
    }
}
