package com.github.kfedor.xpayment.adapter.health.service;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.model.HealthSnapshot;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.health.spi.HealthComponent;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.info.BuildProperties;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthServiceTest {

    @Mock
    private AppProperties appProperties;

    @Mock
    private BuildProperties buildProperties;

    @BeforeEach
    void setUp() {
        AppProperties.Service svc = new AppProperties.Service();
        svc.setName("xpayment-adapter");
        svc.setLabel("service-name");
        appProperties.setService(svc);
        when(appProperties.getService()).thenReturn(svc);

        when(buildProperties.getVersion()).thenReturn("1.2.3");
        when(buildProperties.getTime()).thenReturn(Instant.parse("2025-01-01T00:00:00Z"));

    }

    @Test
    void refreshShouldSetOverallUPWhenAllVitalUp() {
        HealthComponent vitalUp = new StubComponent("db", ComponentKind.VITAL,
                new ComponentHealth("db", Status.UP, Map.of(), Instant.now()));

        HealthComponent nonVitalDown = new StubComponent("analytics", ComponentKind.NECESSARY,
                new ComponentHealth("analytics", Status.DOWN, Map.of("note", "optional"), Instant.now()));

        HealthService service = new HealthService(List.of(vitalUp, nonVitalDown), buildProperties, appProperties);

        service.refresh();

        Optional<HealthSnapshot> opt = service.currentStatus();
        assertThat(opt).isPresent();

        HealthSnapshot snap = opt.get();
        assertThat(snap.name()).isEqualTo("xpayment-adapter");
        assertThat(snap.version()).isEqualTo("1.2.3");
        assertThat(snap.statusDetails().status()).isEqualTo(Status.UP);
        assertThat(snap.statusDetails().components()).containsKeys("db", "analytics");
        assertThat(snap.statusDetails().components().get("analytics").status()).isEqualTo(Status.DOWN);
    }

    @Test
    void refreshShouldSetOverallDOWNWhenAnyVitalIsDown() {
        HealthComponent vitalDown = new StubComponent("postgres", ComponentKind.VITAL,
                new ComponentHealth("postgres", Status.DOWN, Map.of("reason", "timeout"), Instant.now()));

        HealthComponent vitalUp = new StubComponent("xpayment-api", ComponentKind.VITAL,
                new ComponentHealth("xpayment-api", Status.UP, Map.of(), Instant.now()));

        HealthService service = new HealthService(List.of(vitalDown, vitalUp), buildProperties, appProperties);

        service.refresh();

        HealthSnapshot snap = service.currentStatus().orElseThrow();
        assertThat(snap.statusDetails().status()).isEqualTo(Status.DOWN);
        assertThat(snap.statusDetails().components().get("postgres").status()).isEqualTo(Status.DOWN);
    }

    @Test
    void refreshShouldHandleComponentExceptionAsDOWNForThatComponentAndOverallDOWNIfVital() {
        HealthService service = getHealthService();

        service.refresh();

        HealthSnapshot snap = service.currentStatus().orElseThrow();
        assertThat(snap.statusDetails().status()).isEqualTo(Status.DOWN);
        ComponentHealth kafka = snap.statusDetails().components().get("kafka");
        assertThat(kafka.status()).isEqualTo(Status.DOWN);
        assertThat(kafka.details()).containsKeys("error", "message");
    }

    private HealthService getHealthService() {
        HealthComponent throwsVital = new HealthComponent() {
            @Override
            public String name() {
                return "kafka";
            }

            @Override
            public ComponentKind kind() {
                return ComponentKind.VITAL;
            }

            @Override
            public ComponentHealth check() {
                throw new RuntimeException("boom");
            }
        };

        return new HealthService(List.of(throwsVital), buildProperties, appProperties);
    }

    private record StubComponent(String name, ComponentKind kind, ComponentHealth health) implements HealthComponent {

        @Override
        public String name() {
            return name;
        }

        @Override
        public ComponentKind kind() {
            return kind;
        }

        @Override
        public ComponentHealth check() {
            return health;
        }
    }
}