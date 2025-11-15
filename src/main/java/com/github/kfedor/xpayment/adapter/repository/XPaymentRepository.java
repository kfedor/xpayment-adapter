package com.github.kfedor.xpayment.adapter.repository;

import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface XPaymentRepository extends JpaRepository<PendingPaymentEntity, UUID> {
    Optional<PendingPaymentEntity> findByGuid(UUID guid);
}
