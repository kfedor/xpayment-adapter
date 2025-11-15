package com.github.kfedor.xpayment.adapter.health.service;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.model.HealthSnapshot;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.health.spi.HealthComponent;
import com.github.kfedor.xpayment.adapter.health.util.HealthCheckUtil;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final List<HealthComponent> components;
    private final BuildProperties buildProperties;
    private final AppProperties appProperties;

    private final AtomicReference<HealthSnapshot> cache = new AtomicReference<>();

    @Scheduled(fixedDelayString = "${health.service.poll-delay-ms}")
    public void refresh() {
        Map<String, ComponentHealth> results = collectComponentsHealth();
        boolean hasVitalDown = components.stream()
                .filter(component -> component.kind() == ComponentKind.VITAL)
                .map(HealthComponent::name)
                .anyMatch(name -> results.get(name).status() == Status.DOWN);
        
        cache.set(buildSnapshot(results, hasVitalDown));
    }

    public Optional<HealthSnapshot> currentStatus() {
        return Optional.ofNullable(cache.get());
    }

    private Map<String, ComponentHealth> collectComponentsHealth() {
        Map<String, ComponentHealth> results = new LinkedHashMap<>();
        for (HealthComponent healthComponent : components) {
            results.put(healthComponent.name(), safeCheck(healthComponent));
        }
        return results;
    }

    private ComponentHealth safeCheck(HealthComponent healthComponent) {
        try {
            return healthComponent.check();
        } catch (Exception ex) {
            return HealthCheckUtil.down(healthComponent.name(), ex);
        }
    }

    private HealthSnapshot buildSnapshot(Map<String, ComponentHealth> results, boolean hasVitalDown) {
        Status overall = hasVitalDown ? Status.DOWN : Status.UP;
        return new HealthSnapshot(
                appProperties.getService().getName(),
                buildProperties.getVersion(),
                buildProperties.getTime(),
                new HealthSnapshot.StatusDetails(
                        overall,
                        Instant.now(),
                        results
                )
        );
    }
}

