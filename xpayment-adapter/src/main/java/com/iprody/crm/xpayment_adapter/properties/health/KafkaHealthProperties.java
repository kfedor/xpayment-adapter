package com.iprody.crm.xpayment_adapter.properties.health;

import com.iprody.crm.xpayment_adapter.health.model.ComponentKind;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "health.kafka")
public class KafkaHealthProperties {

    private String name;
    private ComponentKind kind;
    private String bootstrapServers;
    private int timeoutMs;

}
