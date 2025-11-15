package com.github.kfedor.xpayment.adapter.kafka;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import com.github.kfedor.xpayment.adapter.service.XPaymentApiServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentRequestListener {

    private final XPaymentApiServiceImpl xPaymentApiServiceImpl;
    private final KafkaResponseProducer kafkaResponseProducer;
    private final AppProperties appProperties;

    @KafkaListener(
            topics = "${spring.kafka.topics.incoming-payments}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory")
    public void listen(PaymentInitiationRequestDTO requestDto) {
        String traceId = MDC.get(appProperties.getTraceId().getMdcKey());
        log.info("Received payment request: {}, traceId: {}", requestDto, traceId);
        try {
            ChargeResponseDTO chargeResponseDTO = xPaymentApiServiceImpl.initiatePayment(requestDto);
            log.info("X Payment API response: status={}, chargeId={}, traceId={}",
                    chargeResponseDTO.getStatus(), chargeResponseDTO.getId(), traceId);
            kafkaResponseProducer.sendResponse(chargeResponseDTO, requestDto.guid(), requestDto.inquiryRefId());
        } catch (Exception ex) {
            log.error("Failed to process payment request, traceId={}, request={}", traceId, requestDto, ex);
        }
    }
}
