package com.iprody.crm.xpayment_adapter.config;

import com.iprody.crm.xpayment_adapter.properties.XPaymentApiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final XPaymentApiProperties xPaymentApiProperties;

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .baseUrl(xPaymentApiProperties.getBaseUrl())
                .build();
    }
}
