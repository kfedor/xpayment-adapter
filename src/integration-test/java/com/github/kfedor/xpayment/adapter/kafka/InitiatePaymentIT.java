package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.stub.MockServerStubs;
import com.github.kfedor.xpayment.adapter.util.TestData;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class InitiatePaymentIT extends AbstractIT {

    private final String INPUT_TOPIC = "payment.initiated";
    private final String OUTPUT_TOPIC = "payment.response";
    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    private XPaymentRepository xPaymentRepository;
    @Autowired
    private XPaymentApiProperties xPaymentApiProperties;

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        xPaymentRepository.deleteAll();
    }

    @Test
    void shouldReadFromTopicCallExternalApiSaveToDbAndPublishResult() throws IOException {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO requestDTO = TestData.paymentInit(guid, inquiry);

        UUID chargeId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        MockServerClient client = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
        MockServerStubs.stubCreateChargeProcessing(
                client,
                xPaymentApiProperties,
                TestData.processingResponse(chargeId, requestDTO, createdAt), objectMapper
        );

        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), OUTPUT_TOPIC);

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), requestDTO);

        await().atMost(Duration.ofSeconds(60)).untilAsserted(() -> {
            Optional<PendingPaymentEntity> inDb = xPaymentRepository.findById(chargeId);
            assertThat(inDb).isPresent();
            assertThat(inDb.get().getGuid()).isEqualTo(requestDTO.guid());
            assertThat(inDb.get().getInquiryRefId()).isEqualTo(requestDTO.inquiryRefId());
            assertThat(inDb.get().getStatus()).isEqualTo("PROCESSING");
            assertThat(inDb.get().getCreatedAt()).isNotNull();
        });

        ConsumerRecord<String, String> record = outConsumer.pollOne(Duration.ofSeconds(10));
        assertThat(record).isNotNull();
        assertThat(record.topic()).isEqualTo(OUTPUT_TOPIC);
        assertThat(record.key()).isEqualTo(guid.toString());

        PaymentInitiationResponseDTO response =
                objectMapper.readValue(record.value(), PaymentInitiationResponseDTO.class);

        assertThat(response.guid()).isEqualTo(requestDTO.guid());
        assertThat(response.inquiryRefId()).isEqualTo(requestDTO.inquiryRefId());
        assertThat(response.transactionRefId()).isEqualTo(chargeId);
        assertThat(response.currency()).isEqualTo(requestDTO.currency());
        assertThat(response.status()).isEqualTo(ChargeStatus.PROCESSING);
    }
}
