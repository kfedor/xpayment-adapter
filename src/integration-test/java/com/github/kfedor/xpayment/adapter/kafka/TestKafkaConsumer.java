package com.github.kfedor.xpayment.adapter.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

public class TestKafkaConsumer {

    private KafkaConsumer<String, String> consumer;

    public void start(String bootstrapServers, String groupId, String topic) {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");

        consumer = new KafkaConsumer<>(properties);
        consumer.subscribe(List.of(topic));
    }

    public ConsumerRecord<String, String> pollOne(Duration timeout) {
        var records = consumer.poll(timeout);
        if (records.isEmpty()) return null;
        return records.iterator().next();
    }

    public void closeQuietly() {
        if (consumer != null) {
            try {
                consumer.close();
            } catch (Exception ignored) {
            }
        }
    }
}