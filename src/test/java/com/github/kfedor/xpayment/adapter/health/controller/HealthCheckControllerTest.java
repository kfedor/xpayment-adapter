package com.github.kfedor.xpayment.adapter.health.controller;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.HealthSnapshot;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.health.service.HealthService;
import com.github.kfedor.xpayment.adapter.health.web.HealthCheckController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthCheckControllerTest {

    @Mock
    private HealthService healthService;

    @InjectMocks
    private HealthCheckController controller;

    private static HealthSnapshot snapshot(Status overall) {
        Map<String, ComponentHealth> comps = Map.of(
                "db", new ComponentHealth("db", Status.UP, Map.of(), Instant.parse("2025-01-01T00:00:00Z"))
        );
        return new HealthSnapshot(
                "xpayment-adapter",
                "1.2.3",
                Instant.parse("2025-01-01T00:00:00Z"),
                new HealthSnapshot.StatusDetails(
                        overall,
                        Instant.parse("2025-01-01T00:00:30Z"),
                        comps
                )
        );
    }

    @Test
    void getHealthStatusShouldReturn200WhenOverallUP() {
        HealthSnapshot snapshot = snapshot(Status.UP);
        when(healthService.currentStatus()).thenReturn(Optional.of(snapshot));

        ResponseEntity<HealthSnapshot> response = controller.getHealthStatus();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(snapshot);
    }

    @Test
    void getHealthStatusShouldReturn424WhenOverallDOWN() {
        HealthSnapshot snapshot = snapshot(Status.DOWN);
        when(healthService.currentStatus()).thenReturn(Optional.of(snapshot));

        ResponseEntity<HealthSnapshot> response = controller.getHealthStatus();

        assertThat(response.getStatusCode().value()).isEqualTo(424);
        assertThat(response.getBody()).isEqualTo(snapshot);
    }

    @Test
    void getHealthStatusShouldReturn503WhenNoSnapshotYet() {
        when(healthService.currentStatus()).thenReturn(Optional.empty());

        ResponseEntity<HealthSnapshot> response = controller.getHealthStatus();

        assertThat(response.getStatusCode().value()).isEqualTo(503);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void getHealthStatusShouldReturn500WhenServiceThrows() {
        when(healthService.currentStatus()).thenThrow(new RuntimeException("fail"));

        ResponseEntity<HealthSnapshot> response = controller.getHealthStatus();

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNull();
    }
}