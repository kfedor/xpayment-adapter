package com.iprody.crm.xpayment_adapter.kafka;

import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.service.XPaymentApiServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentRequestListener {

    private final XPaymentApiServiceImpl xPaymentApiServiceImpl;
    private final KafkaResponseProducer kafkaResponseProducer;

    @KafkaListener(
            topics = "${spring.kafka.topics.incoming-payments}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory")
    public void listen(PaymentInitiationRequestDTO requestDto) {
        try {
            log.info("Received payment request: {}", requestDto);
            ChargeResponseDTO chargeResponseDTO = xPaymentApiServiceImpl.initiatePayment(requestDto);
            kafkaResponseProducer.sendResponse(chargeResponseDTO, requestDto.guid(), requestDto.inquiryRefId());
        } catch (Exception ex) {
            log.error("Failed to process payment request after retries: {}", requestDto, ex);
        }
    }
}
