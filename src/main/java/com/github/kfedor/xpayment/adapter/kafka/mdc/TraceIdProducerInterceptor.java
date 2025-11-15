package com.github.kfedor.xpayment.adapter.kafka.mdc;

import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.MDC;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class TraceIdProducerInterceptor implements ProducerInterceptor<String, PaymentInitiationResponseDTO> {

    private String headerName;
    private String mdcKey;

    public TraceIdProducerInterceptor() {
    }

    @Override
    public void configure(Map<String, ?> configs) {
        this.headerName = (String) configs.get("trace.header");
        this.mdcKey = (String) configs.get("trace.mdcKey");

        if (headerName == null || mdcKey == null) {
            throw new IllegalArgumentException("Trace interceptor configuration is missing required properties");
        }
    }

    @Override
    public ProducerRecord<String, PaymentInitiationResponseDTO> onSend(ProducerRecord<String, PaymentInitiationResponseDTO> producerRecord) {

        String traceId = MDC.get(mdcKey);

        if (traceId != null && !traceId.isBlank()) {
            producerRecord.headers().remove(headerName);
            producerRecord.headers().add(headerName, traceId.getBytes(StandardCharsets.UTF_8));
        }
        return producerRecord;
    }

    @Override
    public void onAcknowledgement(RecordMetadata recordMetadata, Exception e) {
    }

    @Override
    public void close() {
    }
}
