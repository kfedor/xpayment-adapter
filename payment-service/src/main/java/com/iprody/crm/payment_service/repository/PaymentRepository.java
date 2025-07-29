package com.iprody.crm.payment_service.repository;

import com.iprody.crm.payment_service.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface PaymentRepository extends
        JpaRepository<Payment, UUID>,
        JpaSpecificationExecutor<Payment> {
}
