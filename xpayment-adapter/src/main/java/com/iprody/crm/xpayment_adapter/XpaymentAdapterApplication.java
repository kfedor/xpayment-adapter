package com.iprody.crm.xpayment_adapter;

import com.iprody.crm.xpayment_adapter.properties.AppProperties;
import com.iprody.crm.xpayment_adapter.properties.KafkaProperties;
import com.iprody.crm.xpayment_adapter.properties.RabbitMQProperties;
import com.iprody.crm.xpayment_adapter.properties.XPaymentApiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        KafkaProperties.class,
        RabbitMQProperties.class,
        XPaymentApiProperties.class,
        AppProperties.class
})
public class XpaymentAdapterApplication {

    public static void main(String[] args) {
        SpringApplication.run(XpaymentAdapterApplication.class, args);
    }
}
