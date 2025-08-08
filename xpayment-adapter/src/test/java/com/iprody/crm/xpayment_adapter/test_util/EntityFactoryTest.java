package com.iprody.crm.xpayment_adapter.test_util;

import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.entity.PendingPaymentEntity;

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
