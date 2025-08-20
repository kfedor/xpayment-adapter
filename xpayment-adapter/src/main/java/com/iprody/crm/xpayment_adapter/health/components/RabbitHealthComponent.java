package com.iprody.crm.xpayment_adapter.health.components;

import com.iprody.crm.xpayment_adapter.health.model.ComponentHealth;
import com.iprody.crm.xpayment_adapter.health.model.ComponentKind;
import com.iprody.crm.xpayment_adapter.health.spi.HealthComponent;
import com.iprody.crm.xpayment_adapter.health.util.HealthCheckUtil;
import com.iprody.crm.xpayment_adapter.properties.health.RabbitHealthProperties;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RabbitHealthComponent implements HealthComponent {

    private final RabbitHealthProperties rabbitHealthProperties;

    private final ConnectionFactory connectionFactory;

    @Override
    public String name() {
        return rabbitHealthProperties.getName();
    }

    @Override
    public ComponentKind kind() {
        return rabbitHealthProperties.getKind();
    }

    @Override
    public ComponentHealth check() {
        final Instant started = Instant.now();
        try {
            probeRabbit();
            return HealthCheckUtil.up(name(), this::baseDetails, HealthCheckUtil.elapsedMs(started), null);
        } catch (Exception ex) {
            return HealthCheckUtil.down(name(), this::baseDetails, ex, HealthCheckUtil.elapsedMs(started));
        }
    }

    private void probeRabbit() throws Exception {
        try (Connection connection = connectionFactory.newConnection("health-check");
             Channel channel = connection.createChannel()) {
        }
    }

    private Map<String, Object> baseDetails() {
        return Map.of(
                "host", rabbitHealthProperties.getHost(),
                "port", rabbitHealthProperties.getPort()
        );
    }

}
