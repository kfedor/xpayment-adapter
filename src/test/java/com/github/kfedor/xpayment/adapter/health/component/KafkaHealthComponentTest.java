package com.github.kfedor.xpayment.adapter.health.component;

import com.github.kfedor.xpayment.adapter.health.components.KafkaHealthComponent;
import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.health.util.AdminClientFactory;
import com.github.kfedor.xpayment.adapter.properties.health.KafkaHealthProperties;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.common.KafkaFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaHealthComponentTest {

    @Mock
    private KafkaHealthProperties kafkaHealthProperties;
    @Mock
    private AdminClientFactory adminFactory;
    @Mock
    private AdminClient adminClient;
    @Mock
    private ListTopicsResult listTopics;
    @Mock
    private KafkaFuture<Set<String>> future;

    private KafkaHealthComponent component;

    @BeforeEach
    void setup() {
        component = new KafkaHealthComponent(kafkaHealthProperties, adminFactory);
        when(kafkaHealthProperties.getBootstrapServers()).thenReturn("localhost:9092");
        when(kafkaHealthProperties.getTimeoutMs()).thenReturn(500);
        when(kafkaHealthProperties.getName()).thenReturn("kafka");
        when(adminFactory.create(any())).thenReturn(adminClient);
        when(adminClient.listTopics(any())).thenReturn(listTopics);
        when(listTopics.names()).thenReturn(future);
    }

    @Test
    void checkShouldReturnUpWhenKafkaIsAvailable() throws Exception {

        when(future.get(eq(500L), eq(TimeUnit.MILLISECONDS)))
                .thenReturn(Set.of("topic1", "topic2"));

        ComponentHealth result = component.check();

        assertEquals(Status.UP, result.status());
        assertEquals("kafka", result.componentName());
        assertEquals(2, result.details().get("topicsCount"));
        assertEquals("localhost:9092", result.details().get("bootstrapServers"));
        assertInstanceOf(Long.class, result.details().get("latencyMs"));
    }

    @Test
    void checkShouldReturnDownWhenKafkaTimeouts() throws Exception {

        when(future.get(eq(500L), eq(TimeUnit.MILLISECONDS)))
                .thenThrow(new TimeoutException("Kafka timeout"));

        ComponentHealth result = component.check();

        assertEquals(Status.DOWN, result.status());
        assertEquals("kafka", result.componentName());
        assertEquals("TimeoutException", result.details().get("error"));
        assertEquals("Kafka timeout", result.details().get("message"));
        assertEquals("localhost:9092", result.details().get("bootstrapServers"));
        assertInstanceOf(Long.class, result.details().get("latencyMs"));
    }
}
