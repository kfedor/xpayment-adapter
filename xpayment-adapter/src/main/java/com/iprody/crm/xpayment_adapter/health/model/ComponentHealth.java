package com.iprody.crm.xpayment_adapter.health.model;

import java.time.Instant;
import java.util.Map;

public record ComponentHealth(
        String componentName,
        Status status,
        Map<String, Object> details,
        Instant checkedAt
) {
}
