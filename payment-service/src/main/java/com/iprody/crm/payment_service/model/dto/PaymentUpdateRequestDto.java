package com.iprody.crm.payment_service.model.dto;

import com.iprody.crm.payment_service.model.entity.Payment;

import java.math.BigDecimal;

public record PaymentUpdateRequestDto(

        BigDecimal amount,
        String currency,
        Payment.Status status,
        String note
) {

}
