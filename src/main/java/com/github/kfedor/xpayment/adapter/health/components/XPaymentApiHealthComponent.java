package com.github.kfedor.xpayment.adapter.health.components;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.spi.HealthComponent;
import com.github.kfedor.xpayment.adapter.health.util.HealthCheckUtil;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.properties.health.XPaymentHealthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class XPaymentApiHealthComponent implements HealthComponent {

    private final XPaymentHealthProperties xPaymentHealthProperties;
    private final XPaymentApiProperties xPaymentApiProperties;
    private final WebClient webClient;

    @Override
    public String name() {
        return xPaymentHealthProperties.getName();
    }

    @Override
    public ComponentKind kind() {
        return xPaymentHealthProperties.getKind();
    }

    @Override
    public ComponentHealth check() {
        Instant started = Instant.now();
        try {
            probeXPayment();
            return HealthCheckUtil.up(name(), this::baseDetails, HealthCheckUtil.elapsedMs(started), null);
        } catch (Exception ex) {
            return HealthCheckUtil.down(name(), this::baseDetails, ex, HealthCheckUtil.elapsedMs(started));
        }
    }

    private void probeXPayment() {
        webClient.get()
                .uri(xPaymentHealthProperties.getProbePath(), xPaymentHealthProperties.getProbeId())
                .header(xPaymentApiProperties.getHeaders().getAuthorization(), xPaymentApiProperties.getBasicAuthHeader())
                .header(xPaymentApiProperties.getHeaders().getAccount(), xPaymentApiProperties.getAccountId())
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    private Map<String, Object> baseDetails() {
        String baseUrl = Optional.ofNullable(xPaymentApiProperties.getBaseUrl()).orElse("n/a");
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("base-url", baseUrl);
        return details;
    }
}
