package com.iprody.crm.payment_service.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID guid;

    @Column(name = "inquiry_ref_id", nullable = false)
    private UUID inquiryRefId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency;

    @Column(name = "transaction_ref_id", nullable = false)
    private UUID transactionRefId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @CreationTimestamp
    @Column(name = "update_at", nullable = false)
    private Instant updatedAt;

    public enum Status {
        RECEIVED, PENDING, DECLINED, APPROVED, NOT_SENT
    }

    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Payment payment = (Payment) o;
        return Objects.equals(guid, payment.guid)
                && Objects.equals(inquiryRefId, payment.inquiryRefId)
                && Objects.equals(amount, payment.amount)
                && Objects.equals(currency, payment.currency)
                && Objects.equals(transactionRefId, payment.transactionRefId)
                && status == payment.status
                && Objects.equals(note, payment.note)
                && Objects.equals(createdAt, payment.createdAt)
                && Objects.equals(updatedAt, payment.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                guid,
                inquiryRefId,
                amount,
                currency,
                transactionRefId,
                status,
                note,
                createdAt,
                updatedAt
        );
    }
}
