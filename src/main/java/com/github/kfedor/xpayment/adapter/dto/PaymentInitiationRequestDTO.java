package com.github.kfedor.xpayment.adapter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentInitiationRequestDTO(

        @NotNull
        UUID guid,

        @NotNull
        UUID inquiryRefId,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotBlank
        @Size(min = 3, max = 3)
        String currency,

        @NotBlank
        String customer,

        @NotNull
        UUID order,

        @NotBlank
        @Email
        String receiptEmail
) {
}
