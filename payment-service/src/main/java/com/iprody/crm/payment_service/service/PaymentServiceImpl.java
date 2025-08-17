package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import com.iprody.crm.payment_service.mapper.PaymentMapper;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.repository.PaymentRepository;
import com.iprody.crm.payment_service.repository.specification.PaymentSpecifications;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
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
        Payment paymentToSave = paymentMapper.toEntity(dto);
        paymentToSave.setStatus(Payment.Status.PENDING);
        paymentToSave.setCreatedAt(Instant.now());
        paymentToSave.setUpdatedAt(Instant.now());
        paymentToSave.setTransactionRefId(UUID.randomUUID());
        Payment savedPayment = paymentRepository.save(paymentToSave);

        return paymentMapper.toDto(savedPayment);
    }

    @Override
    public PaymentResponseDto findByGuid(final UUID guid) {
        Objects.requireNonNull(guid, "GUID must not be null");
        return paymentRepository
                .findById(guid)
                .map(paymentMapper::toDto)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Payment not found for GUID: " + guid));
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
    ) throws BadRequestException {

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

    @Override
    public void delete(final UUID guid) {
        paymentRepository.deleteById(guid);
    }

    private Pageable validatePageable(final Pageable pageable) {
        int pageSize = pageable.getPageSize() >= 0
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
    ) throws BadRequestException {
        if (exact != null && (after != null
                || before != null
                || start != null
                || end != null)) {
            throw new BadRequestException(
                    "Exact date cannot be combined with other date filters");
        }

        if ((start != null && end == null)
                || (end != null && start == null)) {
            throw new BadRequestException(
                    "Both createdStart and createdEnd "
                            + "must be provided together");
        }

        if (start != null
                && end != null
                && !start.isBefore(end)) {
            throw new BadRequestException(
                    "createdStart must be before createdEnd");
        }
    }
}
