package com.github.kfedor.xpayment.adapter.config.logging;

import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.listener.RecordInterceptor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MdcRecordInterceptor implements RecordInterceptor<String, PaymentInitiationRequestDTO> {

    private final AppProperties appProperties;

    @Override
    public ConsumerRecord<String, PaymentInitiationRequestDTO> intercept(ConsumerRecord<String, PaymentInitiationRequestDTO> record,
                                                                         Consumer<String, PaymentInitiationRequestDTO> consumer) {
        String headerName = appProperties.getTraceId().getHeader();
        String mdcKey = appProperties.getTraceId().getMdcKey();

        String traceId = Optional.ofNullable(record.headers().lastHeader(headerName))
                .map(h -> new String(h.value(), StandardCharsets.UTF_8))
                .orElseGet(() -> MDC.get(mdcKey));

        if (traceId != null && !traceId.isBlank()) {
            traceId = java.util.UUID.randomUUID().toString();
        }
        MDC.put(mdcKey, traceId);
        MDC.put(appProperties.getService().getLabel(), appProperties.getService().getName());

        return record;
    }

    @Override
    public void afterRecord(ConsumerRecord<String, PaymentInitiationRequestDTO> record, Consumer<String, PaymentInitiationRequestDTO> consumer) {
        MDC.clear();
    }
}
