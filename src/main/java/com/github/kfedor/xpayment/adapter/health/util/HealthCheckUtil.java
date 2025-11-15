package com.github.kfedor.xpayment.adapter.health.util;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.Status;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class HealthCheckUtil {

    private HealthCheckUtil() {
    }

    public static long elapsedMs(Instant started) {
        return Duration.between(started, Instant.now()).toMillis();
    }

    public static ComponentHealth up(
            String componentName,
            Supplier<Map<String, Object>> baseDetailsSupplier,
            long tookMs,
            Consumer<Map<String, Object>> detailsCustomizer
    ) {
        Map<String, Object> details = new LinkedHashMap<>(baseDetailsSupplier.get());
        details.put("latencyMs", tookMs);
        if (detailsCustomizer != null) {
            detailsCustomizer.accept(details);
        }
        return new ComponentHealth(componentName, Status.UP, details, Instant.now());
    }

    public static ComponentHealth down(
            String componentName,
            Supplier<Map<String, Object>> baseDetailsSupplier,
            Exception ex,
            long tookMs
    ) {
        Map<String, Object> details = new LinkedHashMap<>(baseDetailsSupplier.get());
        details.put("error", ex.getClass().getSimpleName());
        details.put("message", String.valueOf(ex.getMessage()));
        details.put("latencyMs", tookMs);
        return new ComponentHealth(componentName, Status.DOWN, details, Instant.now());
    }

    public static ComponentHealth down(String componentName, Exception e) {
        Map<String, Object> details = Map.of(
                "error", e.getClass().getSimpleName(),
                "message", String.valueOf(e.getMessage())
        );
        return new ComponentHealth(componentName, Status.DOWN, details, Instant.now());
    }
}
