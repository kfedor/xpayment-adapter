package com.iprody.crm.payment_service.model.dto;

import com.iprody.crm.payment_service.model.entity.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponseDto(

        UUID guid,
        UUID inquiryRefId,
        BigDecimal amount,
        String currency,
        Payment.Status status,
        Instant createdAt
) {

}
