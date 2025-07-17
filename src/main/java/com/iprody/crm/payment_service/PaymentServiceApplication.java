package com.iprody.crm.payment_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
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
