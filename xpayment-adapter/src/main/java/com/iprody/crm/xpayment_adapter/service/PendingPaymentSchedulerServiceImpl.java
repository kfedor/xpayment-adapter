package com.iprody.crm.xpayment_adapter.service;

import com.iprody.crm.xpayment_adapter.client.XPaymentClient;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.entity.PendingPaymentEntity;
import com.iprody.crm.xpayment_adapter.kafka.KafkaResponseProducer;
import com.iprody.crm.xpayment_adapter.repository.XPaymentRepository;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class PendingPaymentSchedulerServiceImpl implements PendingPaymentSchedulerService {

    private final XPaymentRepository repo;
    private final XPaymentClient xPaymentClient;
    private final KafkaResponseProducer kafkaResponseProducer;

    @Override
    @Scheduled(fixedDelayString = "${xpayment.schedule.delay}")
    public void processPendingPayments() {
        List<PendingPaymentEntity> pendingPaymentEntities = repo.findAll();
        for (PendingPaymentEntity paymentEntity : pendingPaymentEntities) {
            ChargeResponseDTO chargeResponseDTO = xPaymentClient.getChargeById(paymentEntity.getChargeId());
            if (!"PROCESSING".equals(chargeResponseDTO.getStatus().toString())) {
                kafkaResponseProducer.sendResponse(chargeResponseDTO, paymentEntity.getGuid(), paymentEntity.getInquiryRefId());
                repo.delete(paymentEntity);
            }
        }
    }
}
