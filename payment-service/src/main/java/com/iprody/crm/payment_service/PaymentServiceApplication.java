package com.iprody.crm.payment_service;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ApplicationPropertiesConfig.class)
public class PaymentServiceApplication {

    /**
     * Starts the payment-service application as a Spring Boot process.
     *
     * @param args command-line arguments passed during application launch.
     */

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }

}
