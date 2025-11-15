package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.util.TestData;
import lombok.SneakyThrows;
import org.apache.kafka.clients.consumer.ConsumerRecord;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class SchedulerApiErrorIT extends AbstractIT {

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
    void setUp() {
        mock = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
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
    void shouldKeepEntityAndNotPublishOnApiError() {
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

        ConsumerRecord<String, String> maybeProcessing =
                outConsumer.pollOne(Duration.ofSeconds(2));


        String statusPath = xpaymentProps.getChargeStatusEndpoint().replace("{id}", chargeId.toString());
        mock.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath(statusPath),
                Times.unlimited()
        ).respond(
                HttpResponse.response().withStatusCode(500)
        );

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                mock.verify(
                        HttpRequest.request()
                                .withMethod("GET")
                                .withPath("/charges/" + chargeId),
                        org.mockserver.verify.VerificationTimes.atLeast(1)
                )
        );

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).hasSize(1)
        );

        boolean extraPublished = false;
        long until = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < until) {
            ConsumerRecord<String, String> rec = outConsumer.pollOne(Duration.ofMillis(200));
            if (rec != null) {
                extraPublished = true;
                break;
            }
        }
        assertThat(extraPublished)
                .as("If GET /charges/{id} fails with error,  re-publication in the output topic should not be performed")
                .isFalse();

        assertThat(xPaymentRepository.findAll())
                .singleElement()
                .satisfies(e -> assertThat(e.getStatus()).isEqualTo(ChargeStatus.PROCESSING.name()));
    }

    @SneakyThrows
    private String processingChargeResponseBody(UUID id, PaymentInitiationRequestDTO req) {
        var node = objectMapper.createObjectNode();
        node.put("id", id.toString());
        node.put("amount", req.amount().toString());
        node.put("currency", req.currency());
        node.put("amountReceived", BigDecimal.ZERO.toString());
        node.putNull("createdAt");
        node.putNull("chargedAt");
        node.put("customer", req.customer());
        // в ответе X-Payment поле "order" — это guid заказа, сервис у вас логирует response.getOrder()
        node.put("order", req.guid().toString());
        node.put("receiptEmail", req.receiptEmail());
        node.put("status", ChargeStatus.PROCESSING.name());
        node.putObject("metadata");
        return objectMapper.writeValueAsString(node);
    }
}