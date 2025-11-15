package com.github.kfedor.xpayment.adapter.rabbitmq;

import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.RabbitMQProperties;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DlqSenderTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private RabbitMQProperties rabbitMQProperties;

    @InjectMocks
    private DlqSender dlqSender;

    @Test
    void shouldSendFailedRequestToDlq() {

        String exchange = "payment.exchange";
        String routingKey = "payment.request.dlq";
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();

        when(rabbitMQProperties.getExchange()).thenReturn(exchange);
        when(rabbitMQProperties.getRoutingKey()).thenReturn(routingKey);

        dlqSender.sendToDlq(request);

        verify(rabbitTemplate).convertAndSend(
                eq(exchange),
                eq(routingKey),
                eq(request)
        );
    }
}
