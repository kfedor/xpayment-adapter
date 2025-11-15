package com.github.kfedor.xpayment.adapter.config;

import com.github.kfedor.xpayment.adapter.config.logging.WebClientTracingLoggingFilter;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final XPaymentApiProperties xPaymentApiProperties;
    private final AppProperties appProperties;

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .baseUrl(xPaymentApiProperties.getBaseUrl())
                .filter(WebClientTracingLoggingFilter.withTracingAndLogging(
                        appProperties.getTraceId().getHeader(),
                        appProperties.getTraceId().getMdcKey(),
                        appProperties.getService().getName()))
                .build();
    }
}
