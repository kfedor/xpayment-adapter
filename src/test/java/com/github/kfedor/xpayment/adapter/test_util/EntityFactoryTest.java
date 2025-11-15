package com.github.kfedor.xpayment.adapter.test_util;

import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;

import java.time.Instant;
import java.util.UUID;

public class EntityFactoryTest {

    public static PendingPaymentEntity createEntity() {
        return new PendingPaymentEntity(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                ChargeStatus.PROCESSING.toString(),
                Instant.now()
        );
    }

    public static PendingPaymentEntity createEntityWithStatus(ChargeStatus chargeStatus) {
        return new PendingPaymentEntity(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                chargeStatus.toString(),
                Instant.now()
        );
    }

}
