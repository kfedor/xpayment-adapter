package com.iprody.crm.xpayment_adapter.dto;

import com.iprody.crm.xpayment_adapter.dto.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentInitiationResponseDTO(
        UUID guid,
        UUID inquiryRefId,
        BigDecimal amount,
        String currency,
        UUID transactionRefId,
        PaymentStatus status
) {
}
