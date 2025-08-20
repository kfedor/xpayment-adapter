package com.iprody.crm.xpayment_adapter.health.components;

import com.iprody.crm.xpayment_adapter.health.model.ComponentHealth;
import com.iprody.crm.xpayment_adapter.health.model.ComponentKind;
import com.iprody.crm.xpayment_adapter.health.spi.HealthComponent;
import com.iprody.crm.xpayment_adapter.health.util.AdminClientFactory;
import com.iprody.crm.xpayment_adapter.health.util.HealthCheckUtil;
import com.iprody.crm.xpayment_adapter.properties.health.KafkaHealthProperties;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class KafkaHealthComponent implements HealthComponent {

    private final KafkaHealthProperties props;
    private final AdminClientFactory adminClientFactory;

    @Override
    public String name() {
        return props.getName();
    }

    @Override
    public ComponentKind kind() {
        return props.getKind();
    }

    @Override
    public ComponentHealth check() {
        Instant started = Instant.now();
        try (AdminClient admin = adminClientFactory.create(adminProps())) {
            int topicsCount = probeTopicsCount(admin);
            return HealthCheckUtil.up(name(),
                    this::baseDetails,
                    HealthCheckUtil.elapsedMs(started),
                    details -> details.put("topicsCount", topicsCount));
        } catch (Exception ex) {
            return HealthCheckUtil.down(name(), this::baseDetails, ex, HealthCheckUtil.elapsedMs(started));
        }
    }

    private Properties adminProps() {
        Properties properties = new Properties();
        properties.put("bootstrap.servers", props.getBootstrapServers());
        return properties;
    }

    private ListTopicsOptions listOptions() {
        return new ListTopicsOptions().timeoutMs(props.getTimeoutMs());
    }

    private int probeTopicsCount(AdminClient admin) throws Exception {
        Set<String> names = admin.listTopics(listOptions())
                .names()
                .get(props.getTimeoutMs(), TimeUnit.MILLISECONDS);
        return names.size();
    }

    private Map<String, Object> baseDetails() {
        return Map.of("bootstrapServers", props.getBootstrapServers());
    }

}
