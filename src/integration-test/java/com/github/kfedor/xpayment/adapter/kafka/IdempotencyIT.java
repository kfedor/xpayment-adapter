package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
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
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.MessageListenerContainer;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class IdempotencyIT extends AbstractIT {

    private static final String INPUT_TOPIC = "payment.initiated";
    private static final String OUTPUT_TOPIC = "payment.response";

    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();
    private MockServerClient mock;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    private KafkaListenerEndpointRegistry registry;
    @Autowired
    private XPaymentRepository xPaymentRepository;
    @Autowired
    private XPaymentApiProperties xPaymentApiProperties;
    @Autowired
    private ObjectMapper objectMapper;

    private static UUID challengeSafe(UUID id) {
        return Objects.requireNonNull(id, "chargeId must not be null");
    }

    @BeforeEach
    void setUp() throws Exception {
        mock = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
        mock.reset();

        ensureTopicsExist();

        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), OUTPUT_TOPIC);

        xPaymentRepository.deleteAll();

        waitForKafkaListenerReady();

        stubAllGetsAsProcessing();
    }

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        xPaymentRepository.deleteAll();
        mock.reset();
    }

    @Test
    void shouldBeIdempotentForDuplicateInputSameGuidOnlyOneDbRecordAndOneExternalCallAndMaxOneOutput() throws Exception {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO request = TestData.paymentInit(guid, inquiry);

        UUID chargeId = UUID.randomUUID();
        mock.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath(xPaymentApiProperties.getChargeEndpoint()),
                Times.unlimited()
        ).respond(HttpResponse.response()
                .withStatusCode(200)
                .withHeader("Content-Type", "application/json")
                .withBody(processingChargeResponseBody(challengeSafe(chargeId), request)));

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), request);
        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), request);

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                mock.verify(
                        HttpRequest.request()
                                .withMethod("POST")
                                .withPath(xPaymentApiProperties.getChargeEndpoint()),
                        org.mockserver.verify.VerificationTimes.exactly(1)
                )
        );

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).hasSize(1)
        );

        ConsumerRecord<String, String> first = await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> outConsumer.pollOne(Duration.ofMillis(300)), Objects::nonNull);
        assertThat(first).as("First message should come").isNotNull();

        ConsumerRecord<String, String> second = outConsumer.pollOne(Duration.ofSeconds(1));
        assertThat(second)
                .as("There should not be second message")
                .isNull();
    }

    private void waitForKafkaListenerReady() {
        var containers = registry.getListenerContainers();
        assertThat(containers)
                .as("There must be at least one Kafka listener container in the registry.")
                .isNotEmpty();

        MessageListenerContainer container = containers.iterator().next();
        ConcurrentMessageListenerContainer<?, ?> concurrent = (ConcurrentMessageListenerContainer<?, ?>) container;

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(concurrent.getAssignedPartitions()).isNotEmpty()
        );
    }

    private void stubAllGetsAsProcessing() {
        mock.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/charges/.*"),
                Times.unlimited()
        ).respond(HttpResponse.response()
                .withStatusCode(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"status\":\"PROCESSING\"}"));
    }

    private void ensureTopicsExist() throws Exception {
        Map<String, Object> cfg = Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        try (AdminClient admin = AdminClient.create(cfg)) {
            List<NewTopic> topics = List.of(
                    new NewTopic(INPUT_TOPIC, 1, (short) 1),
                    new NewTopic(OUTPUT_TOPIC, 1, (short) 1)
            );
            CreateTopicsResult result = admin.createTopics(topics);
            for (KafkaFuture<Void> f : result.values().values()) {
                try {
                    f.get();
                } catch (ExecutionException e) {
                    if (!(e.getCause() instanceof TopicExistsException)) {
                        throw e; // другие ошибки — пусть падают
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
        node.put("status", "PROCESSING");
        node.putObject("metadata");
        return objectMapper.writeValueAsString(node);
    }
    
}