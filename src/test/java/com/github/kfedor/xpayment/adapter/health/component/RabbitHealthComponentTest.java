package com.github.kfedor.xpayment.adapter.health.component;

import com.github.kfedor.xpayment.adapter.health.components.RabbitHealthComponent;
import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.properties.health.RabbitHealthProperties;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RabbitHealthComponentTest {

    @Mock
    private RabbitHealthProperties rabbitHealthProperties;

    @Mock
    private ConnectionFactory connectionFactory;

    @Mock
    private Connection connection;

    @Mock
    private Channel channel;

    private RabbitHealthComponent rabbitHealthComponent;

    @BeforeEach
    void setup() {
        when(rabbitHealthProperties.getName()).thenReturn("rabbitmq");
        when(rabbitHealthProperties.getHost()).thenReturn("localhost");
        when(rabbitHealthProperties.getPort()).thenReturn(5672);

        rabbitHealthComponent = new RabbitHealthComponent(rabbitHealthProperties, connectionFactory);
    }

    @Test
    void check_shouldReturnUp_whenRabbitIsAvailable() throws Exception {
        when(connectionFactory.newConnection("health-check")).thenReturn(connection);
        when(connection.createChannel()).thenReturn(channel);

        ComponentHealth result = rabbitHealthComponent.check();

        assertEquals(Status.UP, result.status());
        assertEquals("rabbitmq", result.componentName());
        assertEquals("localhost", result.details().get("host"));
        assertEquals(5672, result.details().get("port"));
        assertInstanceOf(Long.class, result.details().get("latencyMs"));

        verify(connection).createChannel();
        verify(connection).close();
        verify(channel).close();
    }

    @Test
    void check_shouldReturnDown_whenConnectionFails() throws Exception {
        when(connectionFactory.newConnection("health-check")).thenThrow(new RuntimeException("Connection error"));

        ComponentHealth result = rabbitHealthComponent.check();

        assertEquals(Status.DOWN, result.status());
        assertEquals("rabbitmq", result.componentName());
        assertEquals("localhost", result.details().get("host"));
        assertEquals(5672, result.details().get("port"));
        assertEquals("RuntimeException", result.details().get("error"));
        assertEquals("Connection error", result.details().get("message"));
        assertInstanceOf(Long.class, result.details().get("latencyMs"));
    }
}
