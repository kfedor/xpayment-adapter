package com.github.kfedor.xpayment.adapter.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pending_payment")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PendingPaymentEntity {

    @Id
    @Column(name = "charge_id", nullable = false)
    private UUID chargeId;

    @NotNull
    @Column(nullable = false)
    private UUID guid;

    @NotNull
    @Column(nullable = false)
    private UUID inquiryRefId;

    @NotNull
    @Column(nullable = false)
    private String status;

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

}
