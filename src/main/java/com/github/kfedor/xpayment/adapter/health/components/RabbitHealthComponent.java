package com.github.kfedor.xpayment.adapter.health.components;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.spi.HealthComponent;
import com.github.kfedor.xpayment.adapter.health.util.HealthCheckUtil;
import com.github.kfedor.xpayment.adapter.properties.health.RabbitHealthProperties;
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
