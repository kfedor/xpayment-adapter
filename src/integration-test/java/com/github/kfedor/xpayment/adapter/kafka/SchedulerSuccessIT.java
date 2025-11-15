package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.util.TestData;
import lombok.SneakyThrows;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.matchers.Times;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class SchedulerSuccessIT extends AbstractIT {

    private static final String OUTPUT_TOPIC = "payment.response";

    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();

    @Autowired
    private XPaymentRepository xPaymentRepository;

    @Autowired
    private XPaymentApiProperties xPaymentApiProperties;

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
    void shouldMoveProcessingToSuccess_deleteFromDb_andPublishUpdatedResponse() {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO request = TestData.paymentInit(guid, inquiry);

        UUID chargeId = UUID.randomUUID();
        PendingPaymentEntity entity = new PendingPaymentEntity();
        entity.setChargeId(chargeId);
        entity.setGuid(guid);
        entity.setInquiryRefId(inquiry);
        entity.setStatus(ChargeStatus.PROCESSING.name());
        entity.setCreatedAt(Instant.now());
        xPaymentRepository.saveAndFlush(entity);

        String statusPath = xPaymentApiProperties.getChargeStatusEndpoint().replace("{id}", chargeId.toString());
        mock.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath(statusPath),
                Times.unlimited()
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(successChargeResponseBody(chargeId, request))
        );

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                mock.verify(
                        HttpRequest.request()
                                .withMethod("GET")
                                .withPath("/charges/" + chargeId),
                        org.mockserver.verify.VerificationTimes.atLeast(1)
                )
        );

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(xPaymentRepository.findAll()).isEmpty()
        );

        ConsumerRecord<String, String> out = await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> outConsumer.pollOne(Duration.ofMillis(500)), Objects::nonNull);

        assertThat(out).as("output message should come").isNotNull();

        PaymentInitiationResponseDTO payload =
                objectMapper.readValue(out.value(), PaymentInitiationResponseDTO.class);

        assertThat(payload.guid()).isEqualTo(guid);
        assertThat(payload.inquiryRefId()).isEqualTo(inquiry);
        assertThat(payload.status()).isEqualTo(ChargeStatus.SUCCEEDED);
        assertThat(payload.transactionRefId()).isEqualTo(chargeId);
        assertThat(new BigDecimal(payload.amount().toString()))
                .isEqualByComparingTo(request.amount());
        assertThat(payload.currency()).isEqualTo(request.currency());
    }

    @SneakyThrows
    private String successChargeResponseBody(UUID id, PaymentInitiationRequestDTO requestDTO) {
        return chargeResponseBody(
                id,
                requestDTO,
                ChargeStatus.SUCCEEDED,
                requestDTO.amount(),
                null
        );
    }

    @SneakyThrows
    private String chargeResponseBody(UUID id,
                                      PaymentInitiationRequestDTO requestDTO,
                                      ChargeStatus status,
                                      @Nullable BigDecimal amountReceived,
                                      @Nullable Map<String, String> metadata) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("id", id.toString());
        node.put("amount", requestDTO.amount().toString());
        node.put("currency", requestDTO.currency());
        if (amountReceived != null) node.put("amountReceived", amountReceived.toString());
        node.putNull("createdAt");
        node.putNull("chargedAt");
        node.put("customer", requestDTO.customer());
        // order в ответе — это guid заявки (судя по логике сервиса)
        node.put("order", requestDTO.guid().toString());
        node.put("receiptEmail", requestDTO.receiptEmail());
        node.put("status", status.name());
        if (metadata == null) node.putObject("metadata");
        else node.set("metadata", objectMapper.valueToTree(metadata));
        return objectMapper.writeValueAsString(node);
    }
}