package com.github.kfedor.xpayment.adapter.util;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class TestData {

    private TestData() {
    }

    public static PaymentInitiationRequestDTO paymentInit(UUID guid, UUID inquiry) {
        return new PaymentInitiationRequestDTO(
                guid,
                inquiry,
                new BigDecimal("1500.00"),
                "RUB",
                "Ivan Ivanov",
                UUID.randomUUID(),
                "customer@example.com"
        );
    }

    public static ChargeResponseDTO processingResponse(UUID chargeId, PaymentInitiationRequestDTO request, Instant createdAt) {
        return ChargeResponseDTO.builder()
                .id(chargeId)
                .amount(request.amount())
                .currency(request.currency())
                .amountReceived(BigDecimal.ZERO)
                .createdAt(createdAt)
                .chargedAt(null)
                .customer(request.customer())
                .order(request.order())
                .receiptEmail(request.receiptEmail())
                .status(ChargeStatus.PROCESSING)
                .metadata(Map.of("source", "it"))
                .build();
    }

    public static ChargeResponseDTO successResponse(UUID chargeId, PaymentInitiationRequestDTO request, Instant createdAt) {
        return ChargeResponseDTO.builder()
                .id(chargeId)
                .amount(request.amount())
                .currency(request.currency())
                .amountReceived(request.amount())
                .createdAt(createdAt)
                .chargedAt(Instant.now())
                .customer(request.customer())
                .order(request.order())
                .receiptEmail(request.receiptEmail())
                .status(ChargeStatus.SUCCEEDED)
                .metadata(Map.of("source", "it"))
                .build();
    }


}
