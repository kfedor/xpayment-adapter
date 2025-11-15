package com.github.kfedor.xpayment.adapter.test_util;

import com.github.kfedor.xpayment.adapter.dto.ChargeRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class DtoFactoryTest {

    public static PaymentInitiationRequestDTO createRequest() {
        return new PaymentInitiationRequestDTO(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("111.22"),
                "USD",
                "Test Customer",
                UUID.randomUUID(),
                "test@email.com"
        );
    }

    public static PaymentInitiationResponseDTO createResponse() {
        return new PaymentInitiationResponseDTO(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("111.22"),
                "USD",
                UUID.randomUUID(),
                ChargeStatus.PROCESSING
        );
    }

    public static ChargeRequestDTO createChargeRequest() {
        return new ChargeRequestDTO(
                new BigDecimal("111.22").toString(),
                "USD",
                "Test Customer",
                UUID.randomUUID(),
                "test@email.com"
        );
    }

    public static ChargeResponseDTO createChargeResponse() {
        return new ChargeResponseDTO(
                UUID.randomUUID(),
                new BigDecimal("111.22"),
                "USD",
                new BigDecimal("111.22"),
                Instant.now(),
                Instant.now(),
                "Test Customer",
                UUID.randomUUID(),
                "test@email.com",
                ChargeStatus.PROCESSING,
                Map.of("key", "value")
        );
    }

    public static ChargeResponseDTO createChargeResponse(UUID id, String status) {
        return new ChargeResponseDTO(
                id,
                new BigDecimal("111.22"),
                "USD",
                new BigDecimal("111.22"),
                Instant.now(),
                Instant.now(),
                "Test Customer",
                UUID.randomUUID(),
                "test@email.com",
                ChargeStatus.valueOf(status),
                Map.of("key", "value")
        );
    }

}
