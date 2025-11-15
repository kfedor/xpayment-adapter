package com.github.kfedor.xpayment.adapter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "xpayment")
public class AppProperties {

    private Service service;
    private TraceId traceId;

    @Getter
    @Setter
    public static class Service {
        private String name;
        private String label;
    }

    @Getter
    public static class TraceId {

        private final String header;
        private final String mdcKey;

        public TraceId(String header, String mdcKey) {
            this.header = header;
            this.mdcKey = mdcKey;
        }
    }
}
