package com.github.kfedor.xpayment.adapter;

import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import com.github.kfedor.xpayment.adapter.properties.KafkaProperties;
import com.github.kfedor.xpayment.adapter.properties.RabbitMQProperties;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.properties.health.DbHealthProperties;
import com.github.kfedor.xpayment.adapter.properties.health.KafkaHealthProperties;
import com.github.kfedor.xpayment.adapter.properties.health.RabbitHealthProperties;
import com.github.kfedor.xpayment.adapter.properties.health.XPaymentHealthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties({
        KafkaProperties.class,
        RabbitMQProperties.class,
        XPaymentApiProperties.class,
        AppProperties.class,
        DbHealthProperties.class,
        KafkaHealthProperties.class,
        RabbitHealthProperties.class,
        XPaymentHealthProperties.class
})
@EnableScheduling
@EnableRetry
public class XpaymentAdapterApplication {

    public static void main(String[] args) {
        SpringApplication.run(XpaymentAdapterApplication.class, args);
    }
}
