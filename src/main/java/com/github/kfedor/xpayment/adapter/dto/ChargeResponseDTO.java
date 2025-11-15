package com.github.kfedor.xpayment.adapter.dto;

import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ChargeResponseDTO {
    private UUID id;
    private BigDecimal amount;
    private String currency;
    private BigDecimal amountReceived;
    private Instant createdAt;
    private Instant chargedAt;
    private String customer;
    private UUID order;
    private String receiptEmail;
    private ChargeStatus status;
    private Map<String, String> metadata;
}

