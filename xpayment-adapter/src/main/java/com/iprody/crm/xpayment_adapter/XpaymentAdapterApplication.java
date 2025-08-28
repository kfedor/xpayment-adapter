package com.iprody.crm.xpayment_adapter;

import com.iprody.crm.xpayment_adapter.properties.AppProperties;
import com.iprody.crm.xpayment_adapter.properties.KafkaProperties;
import com.iprody.crm.xpayment_adapter.properties.RabbitMQProperties;
import com.iprody.crm.xpayment_adapter.properties.XPaymentApiProperties;
import com.iprody.crm.xpayment_adapter.properties.health.DbHealthProperties;
import com.iprody.crm.xpayment_adapter.properties.health.KafkaHealthProperties;
import com.iprody.crm.xpayment_adapter.properties.health.RabbitHealthProperties;
import com.iprody.crm.xpayment_adapter.properties.health.XPaymentHealthProperties;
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
