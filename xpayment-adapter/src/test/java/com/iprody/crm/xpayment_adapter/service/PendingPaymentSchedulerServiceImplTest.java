package com.iprody.crm.xpayment_adapter.service;

import com.iprody.crm.xpayment_adapter.client.XPaymentClient;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.entity.PendingPaymentEntity;
import com.iprody.crm.xpayment_adapter.kafka.KafkaResponseProducer;
import com.iprody.crm.xpayment_adapter.repository.XPaymentRepository;
import com.iprody.crm.xpayment_adapter.test_util.DtoFactoryTest;
import com.iprody.crm.xpayment_adapter.test_util.EntityFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PendingPaymentSchedulerServiceImplTest {

    @Mock
    private XPaymentRepository repo;

    @Mock
    private XPaymentClient xPaymentClient;

    @Mock
    private KafkaResponseProducer kafkaResponseProducer;

    @InjectMocks
    private PendingPaymentSchedulerServiceImpl service;

    @Test
    void shouldProcessPendingPaymentAndSendResponseAndDeleteEntity() {
        PendingPaymentEntity pendingPaymentEntity = EntityFactoryTest.createEntityWithStatus(ChargeStatus.SUCCEEDED);
        List<PendingPaymentEntity> entities = List.of(pendingPaymentEntity);
        ChargeResponseDTO expectedResponse = DtoFactoryTest.createChargeResponse(pendingPaymentEntity.getChargeId(), ChargeStatus.SUCCEEDED.toString());

        when(repo.findAll()).thenReturn(entities);
        when(xPaymentClient.getChargeById(pendingPaymentEntity.getChargeId())).thenReturn(expectedResponse);

        service.processPendingPayments();

        verify(xPaymentClient).getChargeById(pendingPaymentEntity.getChargeId());
        verify(kafkaResponseProducer).sendResponse(expectedResponse, pendingPaymentEntity.getGuid(), pendingPaymentEntity.getInquiryRefId());
        verify(repo).delete(pendingPaymentEntity);
    }

    @Test
    void shouldDoNothingWhenStatusStillProcessing() {
        PendingPaymentEntity pendingPaymentEntity = EntityFactoryTest.createEntity();
        List<PendingPaymentEntity> entities = List.of(pendingPaymentEntity);
        ChargeResponseDTO chargeResponse = DtoFactoryTest.createChargeResponse();

        when(repo.findAll()).thenReturn(entities);
        when(xPaymentClient.getChargeById(pendingPaymentEntity.getChargeId())).thenReturn(chargeResponse);

        service.processPendingPayments();
        verifyNoInteractions(kafkaResponseProducer);
        verify(repo, never()).delete(any());
    }
}