package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.mapper.PaymentMapper;
import com.iprody.crm.payment_service.model.dto.PaymentFilterRequest;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.dto.PaymentUpdateRequestDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.repository.PaymentRepository;
import com.iprody.crm.payment_service.repository.specification.PaymentSpecifications;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.iprody.crm.payment_service.model.dto.PaymentFilterRequest.DEFAULT_PAGE_NUMBER;
import static com.iprody.crm.payment_service.model.dto.PaymentFilterRequest.DEFAULT_PAGE_SIZE;
import static com.iprody.crm.payment_service.model.dto.PaymentFilterRequest.LARGE_PAGE_SIZE;
import static com.iprody.crm.payment_service.model.dto.PaymentFilterRequest.MID_PAGE_SIZE;


@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    @Transactional
    @Override
    public PaymentResponseDto createPayment(final PaymentRequestDto dto) {
        Payment paymentToSave = paymentMapper.toEntity(dto);
        paymentToSave.setStatus(Payment.Status.PENDING);
        paymentToSave.setCreatedAt(Instant.now());
        paymentToSave.setUpdatedAt(Instant.now());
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
            final PaymentFilterRequest filter) {
        int pageSize = filter.getPageSize() != null
                && List.of(DEFAULT_PAGE_SIZE, MID_PAGE_SIZE, LARGE_PAGE_SIZE)
                .contains(filter.getPageSize())
                ? filter.getPageSize()
                : DEFAULT_PAGE_SIZE;

        Sort sort = Sort.by(
                filter.getSortDirection(),
                filter.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                filter.getPageNumber() != null
                        ? filter.getPageNumber()
                        : DEFAULT_PAGE_NUMBER,
                pageSize,
                sort
        );

        Specification<Payment> spec =
                PaymentSpecifications.buildSpecification(filter);

        return paymentRepository.findAll(spec, pageable)
                .map(paymentMapper::toDto);
    }

    @Transactional
    @Override
    public PaymentResponseDto updatePayment(
            final UUID guid, final PaymentUpdateRequestDto dto) {
        Payment existingPayment = paymentRepository
                .findById(guid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment not found for GUID: " + guid));

        existingPayment = paymentMapper.updateFromDto(existingPayment, dto);
        existingPayment.setUpdatedAt(Instant.now());
        Payment updatedPayment = paymentRepository.save(existingPayment);
        return paymentMapper.toDto(updatedPayment);
    }

    @Override
    public void delete(final UUID guid) {
        paymentRepository.deleteById(guid);
    }
}
