package com.github.kfedor.xpayment.adapter.health.components;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.spi.HealthComponent;
import com.github.kfedor.xpayment.adapter.health.util.HealthCheckUtil;
import com.github.kfedor.xpayment.adapter.properties.health.DbHealthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import javax.sql.DataSource;

@Component
@RequiredArgsConstructor
public class DbHealthComponent implements HealthComponent {

    private final DataSource dataSource;
    private final DbHealthProperties dbHealthProperties;

    @Override
    public String name() {
        return dbHealthProperties.getName();
    }

    @Override
    public ComponentKind kind() {
        return dbHealthProperties.getKind();
    }

    @Override
    public ComponentHealth check() {
        Instant started = Instant.now();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            statement.setQueryTimeout(dbHealthProperties.getQueryTimeoutSec());
            statement.execute(dbHealthProperties.getQuery());
            long millis = Duration.between(started, Instant.now()).toMillis();
            return HealthCheckUtil.up(name(), Map::of, millis, null);
        } catch (Exception ex) {
            return HealthCheckUtil.down(name(), ex);
        }
    }
}
