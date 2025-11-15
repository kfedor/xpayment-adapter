package com.github.kfedor.xpayment.adapter.kafka;

import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.properties.KafkaProperties;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class TraceIdPropagationIT extends AbstractIT {

    private static final String TRACE_HEADER = "X-Trace-Id";

    private final TestKafkaConsumer outConsumer = new TestKafkaConsumer();

    @Autowired
    private KafkaResponseProducer kafkaResponseProducer;

    @Autowired
    private KafkaProperties kafkaProperties;

    @AfterEach
    void tearDown() {
        outConsumer.closeQuietly();
        MDC.clear();
    }

    @Test
    void shouldAddTraceIdHeaderToOutgoingKafkaMessage() {

        String expectedTraceId = "it-" + UUID.randomUUID();

        MDC.put(TRACE_HEADER, expectedTraceId);
        MDC.put("traceId", expectedTraceId);

        String outputTopic = kafkaProperties.getTopics().getPaymentResponse();
        outConsumer.start(kafka.getBootstrapServers(), "it-consumer-" + UUID.randomUUID(), outputTopic);

        UUID requestGuid = UUID.randomUUID();
        UUID inquiryRefId = UUID.randomUUID();

        ChargeResponseDTO chargeResponse = ChargeResponseDTO.builder()
                .id(UUID.randomUUID())
                .order(UUID.randomUUID())
                .amount(new BigDecimal("1500.00"))
                .amountReceived(BigDecimal.ZERO)
                .currency("RUB")
                .status(ChargeStatus.PROCESSING)
                .build();

        kafkaResponseProducer.sendResponse(chargeResponse, requestGuid, inquiryRefId);

        ConsumerRecord<String, String> record = await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> outConsumer.pollOne(Duration.ofMillis(200)), Objects::nonNull);

        assertThat(record).as("Should get message from output topic.").isNotNull();

        Header traceHeader = record.headers().lastHeader(TRACE_HEADER);
        assertThat(traceHeader)
                .as("Message should contain the header %s, which has been added by interceptor", TRACE_HEADER)
                .isNotNull();

        String actualTraceId = new String(traceHeader.value());
        Assertions.assertThat(actualTraceId)
                .as("The value X-Trace-Id should match with MDC")
                .isEqualTo(expectedTraceId);
    }
}