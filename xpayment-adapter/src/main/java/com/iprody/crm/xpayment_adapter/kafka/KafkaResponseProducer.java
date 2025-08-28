package com.iprody.crm.xpayment_adapter.kafka;

import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.mapper.DtoMapper;
import com.iprody.crm.xpayment_adapter.properties.KafkaProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaResponseProducer {

    private final KafkaTemplate<String, PaymentInitiationResponseDTO> kafkaTemplate;
    private final DtoMapper dtoMapper;
    private final KafkaProperties kafkaProperties;

    public void sendResponse(ChargeResponseDTO chargeResponse, UUID requestDtoGuid, UUID requestDtoInquiryRefId) {
        PaymentInitiationResponseDTO responseDTO = dtoMapper.toResponseDTO(chargeResponse, requestDtoGuid, requestDtoInquiryRefId);

        if (responseDTO.status() == ChargeStatus.FAILED) {
            return;
        }

        log.info("Sending payment response for guid={} to topic={}, status={}",
                responseDTO.guid(), kafkaProperties.getTopics().getPaymentResponse(), responseDTO.status());

        kafkaTemplate.send(kafkaProperties.getTopics().getPaymentResponse(), responseDTO.guid().toString(), responseDTO);
    }
}
