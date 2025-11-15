package com.github.kfedor.xpayment.adapter.rabbitmq;

import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.RabbitMQProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DlqSender {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitMQProperties rabbitMQProperties;

    public void sendToDlq(PaymentInitiationRequestDTO requestDTO) {
        rabbitTemplate.convertAndSend(
                rabbitMQProperties.getExchange(),
                rabbitMQProperties.getRoutingKey(),
                requestDTO
        );
    }
}
