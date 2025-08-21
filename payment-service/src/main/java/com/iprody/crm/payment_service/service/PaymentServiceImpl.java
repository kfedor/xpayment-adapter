package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import com.iprody.crm.payment_service.exception.error.ResourceNotFoundException;
import com.iprody.crm.payment_service.exception.error.ValidationException;
import com.iprody.crm.payment_service.mapper.PaymentMapper;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.repository.PaymentRepository;
import com.iprody.crm.payment_service.repository.specification.PaymentSpecifications;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final ApplicationPropertiesConfig propertiesConfig;

    @Transactional
    @Override
    public PaymentResponseDto createPayment(final PaymentRequestDto dto) {
        Instant now = Instant.now();

        Payment paymentToSave = paymentMapper.toEntity(dto);
        paymentToSave.setStatus(Payment.Status.PENDING);
        paymentToSave.setCreatedAt(now);
        paymentToSave.setUpdatedAt(now);
        paymentToSave.setTransactionRefId(UUID.randomUUID());

        Payment savedPayment = paymentRepository.save(paymentToSave);
        return paymentMapper.toDto(savedPayment);
    }

    @Override
    public PaymentResponseDto findByGuid(final UUID guid) {
        return paymentRepository.findById(guid)
                .map(paymentMapper::toDto)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Payment not found for GUID",
                                guid
                        )
                );
    }

    @Override
    public Page<PaymentResponseDto> findPayments(
            final UUID inquiryRefGuid,
            final Payment.Status status,
            final Instant createdAfter,
            final Instant createdBefore,
            final Instant createdStart,
            final Instant createdEnd,
            final Instant createdExact,
            final Pageable pageable
    ) {

        validateDateFilters(
                createdAfter,
                createdBefore,
                createdStart,
                createdEnd,
                createdExact
        );

        Pageable validPageable = validatePageable(pageable);

        Specification<Payment> spec =
                PaymentSpecifications.buildSpecification(
                        inquiryRefGuid,
                        status,
                        createdAfter,
                        createdBefore,
                        createdStart,
                        createdEnd,
                        createdExact
                );

        Page<Payment> page = paymentRepository.findAll(spec, validPageable);

        return page.map(paymentMapper::toDto);
    }

    private Pageable validatePageable(final Pageable pageable) {
        int pageSize = pageable.getPageSize() > 0
                && propertiesConfig.getPagination().getPageSizes()
                .contains(pageable.getPageSize())
                ? pageable.getPageSize()
                : propertiesConfig.getPagination().getDefaultPageSize();

        Sort sort = pageable.getSort();

        int pageNumber = pageable.getPageNumber() >= 0
                ? pageable.getPageNumber()
                : propertiesConfig.getPagination().getDefaultPageNumber();

        return PageRequest.of(pageNumber, pageSize, sort);
    }

    private void validateDateFilters(
            final Instant after,
            final Instant before,
            final Instant start,
            final Instant end,
            final Instant exact
    ) throws ValidationException {

        List<String> errors = new ArrayList<>();

        final boolean hasExact = exact != null;
        final boolean hasAfterOrBefore = (after != null) || (before != null);
        final boolean hasStartOrEnd = (start != null) || (end != null);
        int modes =
                (hasExact ? 1 : 0)
                        + (hasAfterOrBefore ? 1 : 0)
                        + (hasStartOrEnd ? 1 : 0);

        if (modes > 1) {
            errors.add(
                    "Date filters are mutually exclusive: "
                            + "use either 'exact', "
                            + "or ('after'/'before'), "
                            + "or ('start' & 'end')."
            );
        }

        if ((start == null) != (end == null)) {
            errors.add(
                    "Both 'start' and 'end'"
                            + " must be provided together "
                            + "(start=" + start + ", end=" + end + ")"
            );
        }

        if (start != null && end != null && !start.isBefore(end)) {
            errors.add(
                    "'start' must be strictly before 'end' "
                            + "(start=" + start + ", end=" + end + ")"
            );
        }

        if (after != null && before != null && !after.isBefore(before)) {
            errors.add(
                    "'after' must be strictly before 'before' "
                            + "(after=" + after + ", before=" + before + ")"
            );
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(
                    "Invalid date filter combination",
                    errors
            );
        }
    }
}
