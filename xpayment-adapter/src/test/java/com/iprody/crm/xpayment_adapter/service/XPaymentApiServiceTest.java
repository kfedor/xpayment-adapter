package com.iprody.crm.xpayment_adapter.service;

import com.iprody.crm.xpayment_adapter.client.XPaymentClient;
import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.entity.PendingPaymentEntity;
import com.iprody.crm.xpayment_adapter.mapper.DtoMapper;
import com.iprody.crm.xpayment_adapter.mapper.PendingPaymentMapper;
import com.iprody.crm.xpayment_adapter.rabbitmq.DlqSender;
import com.iprody.crm.xpayment_adapter.repository.XPaymentRepository;
import com.iprody.crm.xpayment_adapter.test_util.DtoFactoryTest;
import com.iprody.crm.xpayment_adapter.test_util.EntityFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class XPaymentApiServiceTest {

    @Mock
    private DtoMapper dtoMapper;

    @Mock
    private XPaymentClient xPaymentClient;

    @Mock
    private DlqSender dlqSender;

    @Mock
    private XPaymentRepository xPaymentRepository;

    @Mock
    private PendingPaymentMapper pendingPaymentMapper;

    @InjectMocks
    private XPaymentApiServiceImpl xPaymentApiService;

    @Test
    void initiatePaymentShouldReturnChargeResponseWhenApiSucceeds() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();
        ChargeRequestDTO chargeRequest = DtoFactoryTest.createChargeRequest();
        ChargeResponseDTO expectedResponse = DtoFactoryTest.createChargeResponse();
        PendingPaymentEntity pendingPaymentEntity = EntityFactoryTest.createEntity();

        when(dtoMapper.toChargeRequestDTO(request)).thenReturn(chargeRequest);
        when(xPaymentClient.createCharge(chargeRequest)).thenReturn(expectedResponse);
        when(pendingPaymentMapper.toPendingPaymentEntity(expectedResponse, request)).thenReturn(pendingPaymentEntity);

        ChargeResponseDTO result = xPaymentApiService.initiatePayment(request);

        assertThat(result).isEqualTo(expectedResponse);
        verify(dtoMapper).toChargeRequestDTO(request);
        verify(xPaymentClient).createCharge(chargeRequest);
        verify(xPaymentRepository).save(pendingPaymentEntity);
        verifyNoInteractions(dlqSender);
    }

    @Test
    void recoverShouldSendToDlqAndReturnFailedResponse() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();
        RuntimeException ex = new RuntimeException("API failed");

        ChargeResponseDTO result = xPaymentApiService.recover(ex, request);

        verify(dlqSender).sendToDlq(request);
        assertThat(result.getStatus()).isEqualTo(ChargeStatus.FAILED);
        assertThat(result.getAmount()).isEqualTo(request.amount());
        assertThat(result.getCurrency()).isEqualTo(request.currency());
    }
}
