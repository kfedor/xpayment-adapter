package com.github.kfedor.xpayment.adapter.health.util;

import org.apache.kafka.clients.admin.AdminClient;

import java.util.Properties;

public interface AdminClientFactory {
    AdminClient create(Properties properties);
}
