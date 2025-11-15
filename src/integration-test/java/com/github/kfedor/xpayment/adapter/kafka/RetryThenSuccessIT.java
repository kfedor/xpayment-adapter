package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.util.TestData;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.matchers.Times;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockserver.verify.VerificationTimes.exactly;

public class RetryThenSuccessIT extends AbstractIT {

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
    private ObjectMapper objectMapper;

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        xPaymentRepository.deleteAll();
    }

    @Test
    void shouldRetryTwiceThenSucceed_PersistAndPublish() throws Exception {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO request = TestData.paymentInit(guid, inquiry);

        UUID chargeId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        MockServerClient client = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());


        client.when(
                        HttpRequest.request()
                                .withMethod("POST")
                                .withPath(xPaymentApiProperties.getChargeEndpoint()),
                        Times.exactly(2)
                )
                .respond(
                        HttpResponse.response().withStatusCode(500)
                );

        client.when(
                        HttpRequest.request()
                                .withMethod("POST")
                                .withPath(xPaymentApiProperties.getChargeEndpoint()),
                        Times.unlimited()
                )
                .respond(
                        HttpResponse.response()
                                .withStatusCode(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody(objectMapper.writeValueAsString(
                                        TestData.processingResponse(chargeId, request, createdAt)
                                ))
                );


        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), OUTPUT_TOPIC);

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), request);

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                client.verify(
                        HttpRequest.request().withMethod("POST").withPath(xPaymentApiProperties.getChargeEndpoint()),
                        exactly(3)
                )
        );

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            Optional<PendingPaymentEntity> inDb = xPaymentRepository.findById(chargeId);
            assertThat(inDb).isPresent();
            assertThat(inDb.get().getGuid()).isEqualTo(request.guid());
            assertThat(inDb.get().getInquiryRefId()).isEqualTo(request.inquiryRefId());
            assertThat(inDb.get().getStatus()).isEqualTo("PROCESSING");
            assertThat(inDb.get().getCreatedAt()).isNotNull();
        });

        ConsumerRecord<String, String> record = await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> outConsumer.pollOne(Duration.ofMillis(200)), Objects::nonNull);

        assertThat(record).as("output record").isNotNull();
        assertThat(record.topic()).isEqualTo(OUTPUT_TOPIC);
        assertThat(record.key()).isEqualTo(guid.toString());

        PaymentInitiationResponseDTO response =
                objectMapper.readValue(record.value(), PaymentInitiationResponseDTO.class);

        assertThat(response.guid()).isEqualTo(request.guid());
        assertThat(response.inquiryRefId()).isEqualTo(request.inquiryRefId());
        assertThat(response.transactionRefId()).isEqualTo(chargeId);
        assertThat(response.currency()).isEqualTo(request.currency());
        assertThat(response.status()).isEqualTo(ChargeStatus.PROCESSING);
    }
}