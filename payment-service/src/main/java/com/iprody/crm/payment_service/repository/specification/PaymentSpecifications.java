package com.iprody.crm.payment_service.repository.specification;

import com.iprody.crm.payment_service.model.entity.Payment;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public final class PaymentSpecifications {

    private PaymentSpecifications() {

    }

    public static Specification<Payment> hasGuid(final UUID guid) {
        return (root, query, criteriaBuilder) -> guid == null
                ? null
                : criteriaBuilder.equal(root.get("guid"), guid);
    }

    public static Specification<Payment> hasInquiryRefId(
            final UUID inquiryRefId) {
        return (root, query, criteriaBuilder) -> inquiryRefId == null
                ? null
                : criteriaBuilder.equal(root.get("inquiryRefId"), inquiryRefId);
    }

    public static Specification<Payment> hasStatus(
            final Payment.Status status) {
        return (root, query, criteriaBuilder) -> status == null
                ? null
                : criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<Payment> createdAtBetweenExclusive(
            final Instant after,
            final Instant before) {
        return (root, query, criteriaBuilder) -> {
            if (after == null && before == null) {
                return null;
            }

            if (after == null) {
                return criteriaBuilder.lessThan(root.get("createdAt"), before);
            }
            if (before == null) {
                return criteriaBuilder
                        .greaterThan(root.get("createdAt"), after);
            }

            return criteriaBuilder.and(
                    criteriaBuilder.greaterThan(root.get("createdAt"), after),
                    criteriaBuilder.lessThan(root.get("createdAt"), before)
            );
        };
    }

    public static Specification<Payment> createdAtBetweenInclusive(
            final Instant start,
            final Instant end) {
        return (root, query, criteriaBuilder) -> {
            if (start == null && end == null) {
                return null;
            }

            return criteriaBuilder.and(
                    criteriaBuilder
                            .greaterThanOrEqualTo(root.get("createdAt"), start),
                    criteriaBuilder
                            .lessThanOrEqualTo(root.get("createdAt"), end)
            );
        };
    }

    public static Specification<Payment> createdAtExactly(
            final Instant exactDate) {
        return (root, query, criteriaBuilder) -> exactDate == null
                ? null
                : criteriaBuilder
                .greaterThanOrEqualTo(root.get("createdAt"), exactDate);
    }

    public static Specification<Payment> buildSpecification(
            final UUID inquiryRefGuid,
            final Payment.Status status,
            final Instant createdAfter,
            final Instant createdBefore,
            final Instant createdStart,
            final Instant createdEnd,
            final Instant createdExact
    ) {
        return Specification.allOf(
                hasInquiryRefId(inquiryRefGuid),
                hasStatus(status),
                createdAtBetweenExclusive(
                        createdAfter,
                        createdBefore
                ),
                createdAtBetweenInclusive(
                        createdStart,
                        createdEnd
                ),
                createdAtExactly(createdExact)
        );
    }
}
