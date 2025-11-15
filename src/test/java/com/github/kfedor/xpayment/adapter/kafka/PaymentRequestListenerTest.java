package com.github.kfedor.xpayment.adapter.kafka;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.properties.AppProperties;
import com.github.kfedor.xpayment.adapter.service.XPaymentApiServiceImpl;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentRequestListenerTest {

    private static final String TRACE_HEADER = "X-Trace-Id";
    private static final String TRACE_MDC_KEY = "traceId";
    private static final String TRACE_VALUE = "test-trace-123";
    @Mock
    private XPaymentApiServiceImpl xPaymentApiServiceImpl;
    @Mock
    private KafkaResponseProducer kafkaResponseProducer;
    @Mock
    private AppProperties appProperties;
    @InjectMocks
    private PaymentRequestListener listener;

    @BeforeEach
    void setUp() {
        AppProperties.TraceId trace = new AppProperties.TraceId(TRACE_HEADER, TRACE_MDC_KEY);

        when(appProperties.getTraceId()).thenReturn(trace);

        MDC.put(TRACE_MDC_KEY, TRACE_VALUE);
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void listenShouldCallApiServiceAndSensKafkaResponse() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();
        ChargeResponseDTO chargeResponse = DtoFactoryTest.createChargeResponse();

        when(xPaymentApiServiceImpl.initiatePayment(request)).thenReturn(chargeResponse);

        listener.listen(request);

        verify(xPaymentApiServiceImpl).initiatePayment(request);
        verify(kafkaResponseProducer).sendResponse(chargeResponse, request.guid(), request.inquiryRefId());
        verifyNoMoreInteractions(xPaymentApiServiceImpl, kafkaResponseProducer);
    }

    @Test
    void listenShouldHandleExceptionGracefully() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();

        when(xPaymentApiServiceImpl.initiatePayment(request)).thenThrow(new RuntimeException("Fail"));

        listener.listen(request);

        verify(xPaymentApiServiceImpl).initiatePayment(request);
        verify(kafkaResponseProducer, never()).sendResponse(any(), any(), any());
        verifyNoMoreInteractions(xPaymentApiServiceImpl, kafkaResponseProducer);
    }
}
