package com.iprody.crm.xpayment_adapter.dto;

import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Builder
@Getter
@AllArgsConstructor
public class ChargeResponseDTO {
    private final UUID id;
    private final BigDecimal amount;
    private final String currency;
    private final BigDecimal amountReceived;
    private final Instant createdAt;
    private final Instant chargedAt;
    private final String customer;
    private final String order;
    private final String receiptEmail;
    private final ChargeStatus status;
    private final Map<String, String> metadata;
}

