package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.util.TestData;
import lombok.SneakyThrows;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.errors.TopicExistsException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.matchers.Times;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class SchedulerStillProcessingIT extends AbstractIT {

    private static final String INPUT_TOPIC = "payment.initiated";
    private static final String OUTPUT_TOPIC = "payment.response";

    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    private XPaymentRepository xPaymentRepository;
    @Autowired
    private XPaymentApiProperties xpaymentProps;
    @Autowired
    private ObjectMapper objectMapper;

    private MockServerClient mock;

    @BeforeEach
    void setUp() throws Exception {
        mock = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
        ensureTopicsExist();
        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), OUTPUT_TOPIC);
    }

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        xPaymentRepository.deleteAll();
        mock.reset();
    }

    @Test
    @SneakyThrows
    void shouldKeepProcessingInDbAndNotPublishToKafkaWhenStatusStillProcessing() {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO request = TestData.paymentInit(guid, inquiry);

        UUID chargeId = UUID.randomUUID();
        mock.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath(xpaymentProps.getChargeEndpoint()),
                Times.exactly(1)
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(processingChargeResponseBody(chargeId, request))
        );

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), request);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).hasSize(1)
        );

        String statusPath = xpaymentProps.getChargeStatusEndpoint().replace("{id}", chargeId.toString());
        mock.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath(statusPath),
                Times.unlimited()
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(processingChargeResponseBody(chargeId, request))
        );

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).hasSize(1)
        );

        boolean topicIsEmpty = await()
                .atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(250))
                .until(() -> {
                    ConsumerRecord<String, String> rec = outConsumer.pollOne(Duration.ofMillis(300));
                    return rec == null;
                }, res -> res);

        assertThat(topicIsEmpty)
                .as("No messages should be sent to topic %s while status is PROCESSING", OUTPUT_TOPIC)
                .isTrue();

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                mock.verify(
                        HttpRequest.request()
                                .withMethod("GET")
                                .withPath("/charges/" + chargeId),
                        org.mockserver.verify.VerificationTimes.atLeast(1)
                )
        );
    }

    private void ensureTopicsExist() throws Exception {
        Map<String, Object> cfg = Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        try (AdminClient admin = AdminClient.create(cfg)) {
            List<NewTopic> topics = List.of(
                    new NewTopic("payment.initiated", 1, (short) 1),
                    new NewTopic("payment.response", 1, (short) 1)
            );
            CreateTopicsResult result = admin.createTopics(topics);
            for (KafkaFuture<Void> future : result.values().values()) {
                try {
                    future.get();
                } catch (ExecutionException ex) {
                    if (!(ex.getCause() instanceof TopicExistsException)) {
                        throw ex;
                    }
                }
            }
        }
    }

    @SneakyThrows
    private String processingChargeResponseBody(UUID id, PaymentInitiationRequestDTO req) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("id", id.toString());
        node.put("amount", req.amount().toString());
        node.put("currency", req.currency());
        node.put("amountReceived", BigDecimal.ZERO.toString());
        node.putNull("createdAt");
        node.putNull("chargedAt");
        node.put("customer", req.customer());
        node.put("order", req.guid().toString());
        node.put("receiptEmail", req.receiptEmail());
        node.put("status", ChargeStatus.PROCESSING.name());
        node.putObject("metadata");
        return objectMapper.writeValueAsString(node);
    }
}