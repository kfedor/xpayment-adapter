package com.github.kfedor.xpayment.adapter.service;

import com.github.kfedor.xpayment.adapter.client.XPaymentClient;
import com.github.kfedor.xpayment.adapter.dto.ChargeRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.mapper.DtoMapper;
import com.github.kfedor.xpayment.adapter.mapper.PendingPaymentMapper;
import com.github.kfedor.xpayment.adapter.rabbitmq.DlqSender;
import com.github.kfedor.xpayment.adapter.repository.XPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class XPaymentApiServiceImpl implements XPaymentApiService {

    private final DtoMapper dtoMapper;
    private final XPaymentClient xPaymentClient;
    private final DlqSender dlqSender;
    private final XPaymentRepository xPaymentRepository;
    private final PendingPaymentMapper pendingPaymentMapper;

    @Retryable(
            retryFor = RuntimeException.class,
            maxAttemptsExpression = "${xpayment.retry.maxAttempts}",
            backoff = @Backoff(delayExpression = "${xpayment.retry.delayMs}")
    )
    @Override
    public ChargeResponseDTO initiatePayment(PaymentInitiationRequestDTO requestDTO) {
        log.info("Initiating payment: guid={}, order={}", requestDTO.guid(), requestDTO.order());

        if (log.isTraceEnabled()) {
            log.trace("Initiating payment — full payload: {}", requestDTO);
        }

        Optional<PendingPaymentEntity> existing = xPaymentRepository.findByGuid(requestDTO.guid());
        if (existing.isPresent()) {
            PendingPaymentEntity entity = existing.get();
            log.info("Duplicate guid={}, skip createCharge(); chargeId={}", requestDTO.guid(), entity.getChargeId());
            return xPaymentClient.getChargeById(entity.getChargeId());
        }

        ChargeRequestDTO chargeRequestDTO = dtoMapper.toChargeRequestDTO(requestDTO);
        ChargeResponseDTO chargeResponseDTO = xPaymentClient.createCharge(chargeRequestDTO);

        log.info("Received response for order: {}, status = {}, chargeId = {}",
                chargeResponseDTO.getOrder(),
                chargeResponseDTO.getStatus(),
                chargeResponseDTO.getId());

        PendingPaymentEntity pendingPaymentEntity =
                pendingPaymentMapper.toPendingPaymentEntity(chargeResponseDTO, requestDTO);
        xPaymentRepository.save(pendingPaymentEntity);

        return chargeResponseDTO;
    }

    @Recover
    public ChargeResponseDTO recover(RuntimeException ex, PaymentInitiationRequestDTO requestDTO) {
        log.error("All attempts to initialize the payment has failed: {}", requestDTO, ex);

        dlqSender.sendToDlq(requestDTO);

        return ChargeResponseDTO.builder()
                .id(null)
                .amount(requestDTO.amount())
                .currency(requestDTO.currency())
                .amountReceived(BigDecimal.ZERO)
                .createdAt(null)
                .chargedAt(null)
                .customer(null)
                .order(requestDTO.guid())
                .receiptEmail(null)
                .status(ChargeStatus.FAILED)
                .metadata(Map.of("retries", "exceeded", "reason", ex.getClass().getSimpleName()))
                .build();
    }

}
