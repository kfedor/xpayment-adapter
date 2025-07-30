package com.iprody.crm.xpayment_adapter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "spring.rabbitmq.dlq")
public class RabbitMQProperties {
    private String queue;
    private String exchange;
    private String routingKey;
}
