package com.github.kfedor.xpayment.adapter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "spring.kafka")
public class KafkaProperties {

    private String bootstrapServers;
    private String trustedPackages;
    private Consumer consumer;
    private Producer producer;
    private Topics topics;

    @Getter
    @Setter
    public static class Consumer {
        private String groupId;
        private String autoOffsetReset;
        private String keyDeserializer;
    }

    @Getter
    @Setter
    public static class Producer {
        private String keySerializer;
        private String valueSerializer;
    }

    @Getter
    @Setter
    public static class Topics {
        private String incomingPayments;
        private String paymentResponse;
    }

}
