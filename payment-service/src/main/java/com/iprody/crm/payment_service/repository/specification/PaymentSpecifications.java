package com.iprody.crm.payment_service.repository.specification;

import com.iprody.crm.payment_service.model.dto.PaymentFilterRequest;
import com.iprody.crm.payment_service.model.entity.Payment;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public final class PaymentSpecifications {

    private PaymentSpecifications() {

    }

    public static Specification<Payment> hasGuid(final UUID guid) {
        return (root, query, cb) -> guid == null
                ? null
                : cb.equal(root.get("guid"), guid);
    }

    public static Specification<Payment> hasInquiryRefId(
            final UUID inquiryRefId) {
        return (root, query, cb) -> inquiryRefId == null
                ? null
                : cb.equal(root.get("inquiryRefId"), inquiryRefId);
    }

    public static Specification<Payment> hasStatus(
            final Payment.Status status) {
        return (root, query, cb) -> status == null
                ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Payment> createdAtBetween(
            final Instant from,
            final Instant to) {
        return (root, query, cb) -> {
            if (from == null && to == null) {
                return null;
            }
            if (from == null) {
                return cb.lessThanOrEqualTo(root.get("createdAt"), to);
            }
            if (to == null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), from);
            }
            return cb.between(root.get("createdAt"), from, to);
        };
    }

    public static Specification<Payment> createdAtExactly(
            final Instant exactDate) {
        return (root, query, cb) -> exactDate == null
                ? null
                : cb.greaterThanOrEqualTo(root.get("createdAt"), exactDate);
    }

    public static Specification<Payment> buildSpecification(
            final PaymentFilterRequest filter) {
        return Specification.allOf(
                hasGuid(filter.getGuid()),
                hasInquiryRefId(filter.getInquiryRefId()),
                hasStatus(filter.getStatus()),
                createdAtBetween(
                        filter.getCreatedAtFrom(),
                        filter.getCreatedAtTo()),
                createdAtExactly(filter.getExactCreatedAt())
        );
    }
}
