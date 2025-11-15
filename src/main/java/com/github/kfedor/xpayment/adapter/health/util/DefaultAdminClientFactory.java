package com.github.kfedor.xpayment.adapter.health.util;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class DefaultAdminClientFactory implements AdminClientFactory {
    @Override
    public AdminClient create(Properties properties) {
        return AdminClient.create(properties);
    }
}
