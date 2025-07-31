package com.iprody.crm.xpayment_adapter.test_util;

import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.dto.enums.PaymentStatus;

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
                "Test Order",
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
                PaymentStatus.PENDING
        );
    }

    public static ChargeRequestDTO createChargeRequest() {
        return new ChargeRequestDTO(
                new BigDecimal("111.22").toString(),
                "USD",
                "Test Customer",
                "Test Order",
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
                "Test Order",
                "test@email.com",
                ChargeStatus.PROCESSING,
                Map.of("key", "value")
        );
    }

}
