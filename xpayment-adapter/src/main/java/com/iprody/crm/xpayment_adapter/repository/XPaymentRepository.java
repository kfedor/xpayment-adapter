package com.iprody.crm.xpayment_adapter.repository;

import com.iprody.crm.xpayment_adapter.entity.PendingPaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface XPaymentRepository extends JpaRepository<PendingPaymentEntity, UUID> {
    Optional<PendingPaymentEntity> findByGuid(UUID guid);
}
