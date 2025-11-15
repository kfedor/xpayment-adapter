package com.github.kfedor.xpayment.adapter.dto;

import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentInitiationResponseDTO(
        UUID guid,
        UUID inquiryRefId,
        BigDecimal amount,
        String currency,
        UUID transactionRefId,
        ChargeStatus status
) {
}
