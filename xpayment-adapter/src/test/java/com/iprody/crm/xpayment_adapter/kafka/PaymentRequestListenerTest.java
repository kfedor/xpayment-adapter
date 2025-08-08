package com.iprody.crm.xpayment_adapter.kafka;

import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.service.XPaymentApiServiceImpl;
import com.iprody.crm.xpayment_adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentRequestListenerTest {

    @Mock
    private XPaymentApiServiceImpl xPaymentApiServiceImpl;

    @Mock
    private KafkaResponseProducer kafkaResponseProducer;

    @InjectMocks
    private PaymentRequestListener listener;

    @Test
    void listenShouldCallApiServiceAndSensKafkaResponse() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();
        ChargeResponseDTO chargeResponse = DtoFactoryTest.createChargeResponse();

        when(xPaymentApiServiceImpl.initiatePayment(request)).thenReturn(chargeResponse);

        listener.listen(request);

        verify(xPaymentApiServiceImpl).initiatePayment(request);
        verify(kafkaResponseProducer).sendResponse(chargeResponse, request.guid(), request.inquiryRefId());
    }

    @Test
    void listen_ShouldHandleExceptionGracefully() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();

        when(xPaymentApiServiceImpl.initiatePayment(request)).thenThrow(new RuntimeException("Fail"));

        listener.listen(request);

        verify(kafkaResponseProducer, never()).sendResponse(any(), any(), any());
    }
}
