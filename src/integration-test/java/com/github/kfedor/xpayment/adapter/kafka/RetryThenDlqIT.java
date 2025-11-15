package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.RabbitMQProperties;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.util.TestData;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.matchers.Times;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.kafka.core.KafkaTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.awaitility.Awaitility.await;

public class RetryThenDlqIT extends AbstractIT {

    private static final String INPUT_TOPIC = "payment.initiated";
    private static final String OUTPUT_TOPIC = "payment.response";
    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private XPaymentRepository xPaymentRepository;

    @Autowired
    private XPaymentApiProperties xPaymentApiProperties;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Autowired
    private RabbitMQProperties rabbitMQProperties;

    @Autowired
    private Environment environment;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));
    }

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        xPaymentRepository.deleteAll();
    }

    @Test
    void shouldRetryAndRouteToDlqNoDbNoKafkaOut() throws Exception {
        declareDlqInfrastructure();

        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO requestDTO = TestData.paymentInit(guid, inquiry);

        MockServerClient mockServerClient = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath(xPaymentApiProperties.getChargeEndpoint()),
                Times.unlimited()
        ).respond(HttpResponse.response().withStatusCode(500));

        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), OUTPUT_TOPIC);

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), requestDTO);

        int maxAttempts = Integer.parseInt(
                Objects.requireNonNullElse(environment.getProperty("xpayment.retry.maxAttempts"), "3"));

        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
                mockServerClient.verify(
                        HttpRequest.request().withMethod("POST").withPath(xPaymentApiProperties.getChargeEndpoint()),
                        org.mockserver.verify.VerificationTimes.exactly(maxAttempts)
                )
        );

        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).isEmpty()
        );

        await()
                .atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofMillis(200))
                .untilAsserted(() -> {
                    ConsumerRecord<String, String> record = outConsumer.pollOne(Duration.ofMillis(200));
                    assertThat(record)
                            .as("Output topic should not have any messages.")
                            .isNull();
                });

        PaymentInitiationRequestDTO fromDlq = await()
                .atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofMillis(200))
                .until(this::receiveFromDlq, Objects::nonNull);

        assertThat(fromDlq.guid()).isEqualTo(requestDTO.guid());
        assertThat(fromDlq.inquiryRefId()).isEqualTo(requestDTO.inquiryRefId());
        assertThat(fromDlq.currency()).isEqualTo(requestDTO.currency());
    }

    private void declareDlqInfrastructure() {
        DirectExchange directExchange = new DirectExchange(rabbitMQProperties.getExchange(), true, false);
        Queue queue = new Queue(rabbitMQProperties.getQueue(), true);
        Binding binding = BindingBuilder.bind(queue)
                .to(directExchange)
                .with(rabbitMQProperties.getRoutingKey());
        amqpAdmin.declareExchange(directExchange);
        amqpAdmin.declareQueue(queue);
        amqpAdmin.declareBinding(binding);
    }

    private PaymentInitiationRequestDTO receiveFromDlq() {
        Message message = rabbitTemplate.receive(rabbitMQProperties.getQueue());
        if (message == null) {
            return null;
        }
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            return objectMapper.readValue(body, PaymentInitiationRequestDTO.class);
        } catch (Exception ex) {
            Assertions.fail("Failed to parse DLQ message as PaymentInitiationRequestDTO", ex);
            return null;
        }
    }
}
