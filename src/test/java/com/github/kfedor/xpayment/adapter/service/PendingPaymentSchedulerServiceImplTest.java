package com.github.kfedor.xpayment.adapter.service;

import com.github.kfedor.xpayment.adapter.client.XPaymentClient;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.kafka.KafkaResponseProducer;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
import com.github.kfedor.xpayment.adapter.test_util.EntityFactoryTest;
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