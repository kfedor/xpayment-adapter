package com.iprody.crm.payment_service.model.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequestDto(

        @NotNull(message = "Inquiry reference ID cannot be null")
        UUID inquiryRefId,

        @NotNull(message = "Amount cannot be null")
        @Positive(message = "Amount must be positive")
        @Digits(integer = 15, fraction = 2,
                message = "Amount must have up to 15"
                        + " integer digits and 2 fraction digits")
        BigDecimal amount,

        @NotBlank(message = "Currency cannot be blank")
        @Size(min = 3, max = 3,
                message = "Currency must be a 3-letter code")
        String currency,

        @Size(max = 255,
                message = "Note cannot exceed 255 characters")
        String note
) {

}
