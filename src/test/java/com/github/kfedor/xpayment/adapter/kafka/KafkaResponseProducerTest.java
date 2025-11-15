package com.github.kfedor.xpayment.adapter.kafka;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import com.github.kfedor.xpayment.adapter.mapper.DtoMapper;
import com.github.kfedor.xpayment.adapter.properties.KafkaProperties;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class KafkaResponseProducerTest {

    @Mock
    private KafkaTemplate<String, PaymentInitiationResponseDTO> kafkaTemplate;
    @Mock
    private DtoMapper dtoMapper;
    @Mock
    private KafkaProperties kafkaProperties;
    @Mock
    private KafkaProperties.Topics topics;

    @InjectMocks
    private KafkaResponseProducer producer;

    @Test
    void shouldSendPaymentResponse() {

        String paymentResponse = "payment.response";

        PaymentInitiationRequestDTO requestDTO = DtoFactoryTest.createRequest();
        ChargeResponseDTO chargeResponseDTO = DtoFactoryTest.createChargeResponse();
        PaymentInitiationResponseDTO responseDTO = DtoFactoryTest.createResponse();

        when(dtoMapper.toResponseDTO(chargeResponseDTO, requestDTO.guid(), requestDTO.inquiryRefId())).thenReturn(responseDTO);
        when(kafkaProperties.getTopics()).thenReturn(topics);
        when(topics.getPaymentResponse()).thenReturn(paymentResponse);

        producer.sendResponse(chargeResponseDTO, requestDTO.guid(), requestDTO.inquiryRefId());

        verify(dtoMapper).toResponseDTO(chargeResponseDTO, requestDTO.guid(), requestDTO.inquiryRefId());
        verify(kafkaTemplate).send(
                eq(paymentResponse),
                eq(responseDTO.guid().toString()),
                eq(responseDTO)
        );
    }

}

