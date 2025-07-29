package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.mapper.PaymentMapper;
import com.iprody.crm.payment_service.model.dto.PaymentFilterRequest;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.repository.PaymentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    void createPayment_WithValidData_ShouldReturnCorrectDto() {
        UUID inquiryRefId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("100.00");
        String currency = "USD";
        String note = "Test payment";
        UUID transactionRefId = UUID.randomUUID();

        PaymentRequestDto paymentRequestDto = new PaymentRequestDto(inquiryRefId, amount, currency, note);

        Payment paymentToSave = Payment.builder()
                .inquiryRefId(inquiryRefId)
                .amount(amount)
                .currency(currency)
                .note(note)
                .transactionRefId(transactionRefId)
                .status(Payment.Status.PENDING)
                .build();

        Payment savedPayment = Payment.builder()
                .guid(UUID.randomUUID())
                .inquiryRefId(inquiryRefId)
                .amount(amount)
                .currency(currency)
                .note(note)
                .transactionRefId(transactionRefId)
                .status(Payment.Status.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        PaymentResponseDto expectedDto = new PaymentResponseDto(
                savedPayment.getGuid(),
                savedPayment.getInquiryRefId(),
                savedPayment.getAmount(),
                savedPayment.getCurrency(),
                savedPayment.getStatus(),
                savedPayment.getCreatedAt());

        when(paymentMapper.toEntity(paymentRequestDto)).thenReturn(paymentToSave);
        when(paymentRepository.save(paymentToSave)).thenReturn(savedPayment);
        when(paymentMapper.toDto(savedPayment)).thenReturn(expectedDto);

        PaymentResponseDto result = paymentService.createPayment(paymentRequestDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals(Payment.Status.PENDING, result.status());
        assertNotNull(result.guid());
        assertNotNull(result.createdAt());

        verify(paymentMapper).toEntity(paymentRequestDto);
        verify(paymentRepository).save(paymentToSave);
        verify(paymentMapper).toDto(savedPayment);
    }

    @Test
    void createPayment_ShouldSetPendingStatus_RegardlessOfInput() {
        PaymentRequestDto createDto = new PaymentRequestDto(
                UUID.randomUUID(),
                new BigDecimal("100.00"),
                "USD",
                "Test"
        );

        Payment mockPaymentEntity = Payment.builder()
                .status(Payment.Status.APPROVED)
                .build();

        Payment savedPayment = Payment.builder()
                .status(Payment.Status.PENDING)
                .guid(UUID.randomUUID())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(paymentMapper.toEntity(any(PaymentRequestDto.class))).thenReturn(mockPaymentEntity);

        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        PaymentResponseDto expectedDto = new PaymentResponseDto(
                null,
                null,
                null,
                null,
                Payment.Status.PENDING,
                null);

        when(paymentMapper.toDto(savedPayment)).thenReturn(expectedDto);

        PaymentResponseDto result = paymentService.createPayment(createDto);

        verify(paymentMapper).toEntity(createDto);
        verify(paymentRepository).save(mockPaymentEntity);
        verify(paymentMapper).toDto(savedPayment);

        assertThat(result).isNotNull();
        assertThat(result.status()).isEqualTo(Payment.Status.PENDING);
    }

    @Test
    void findByGuid_WhenPaymentExists_ShouldReturnCorrectDto() {
        UUID guid = UUID.randomUUID();
        Payment payment = Payment.builder()
                .guid(guid)
                .inquiryRefId(UUID.randomUUID())
                .amount(new BigDecimal("200.00"))
                .currency("EUR")
                .transactionRefId(UUID.randomUUID())
                .status(Payment.Status.APPROVED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        PaymentResponseDto expectedDto = new PaymentResponseDto(
                payment.getGuid(),
                payment.getInquiryRefId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getCreatedAt());

        when(paymentRepository.findById(guid)).thenReturn(Optional.of(payment));
        when(paymentMapper.toDto(payment)).thenReturn(expectedDto);

        PaymentResponseDto result = paymentService.findByGuid(guid);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(paymentRepository).findById(guid);
        verify(paymentMapper).toDto(payment);
    }

    @Test
    void findByGuid_WhenPaymentNotExists_ShouldThrowEntityNotFoundException() {
        UUID guid = UUID.randomUUID();
        when(paymentRepository.findById(guid)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> paymentService.findByGuid(guid),
                "Expected EntityNotFoundException when payment not found"
        );

        assertEquals(
                "Payment not found for GUID: " + guid,
                exception.getMessage(),
                "Exception message should contain GUID"
        );
        verify(paymentRepository).findById(guid);
        verifyNoInteractions(paymentMapper);
    }

    @Test
    void findPayments_WithDefaultFilter_ShouldReturnPage() {
        PaymentFilterRequest filter = new PaymentFilterRequest();

        Payment payment = Payment.builder()
                .guid(UUID.randomUUID())
                .status(Payment.Status.PENDING)
                .createdAt(Instant.now())
                .build();

        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));

        when(paymentRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(paymentPage);

        Page<PaymentResponseDto> result = paymentService.findPayments(filter);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(paymentRepository).findAll(any(Specification.class),
                eq(PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @Test
    void findPayments_WithCustomFilter_ShouldApplyCorrectSpecification() {
        UUID inquiryRefId = UUID.randomUUID();
        Instant from = Instant.now().minus(1, ChronoUnit.DAYS);
        Instant to = Instant.now();

        PaymentFilterRequest filter = new PaymentFilterRequest();
        filter.setInquiryRefId(inquiryRefId);
        filter.setStatus(Payment.Status.APPROVED);
        filter.setCreatedAtFrom(from);
        filter.setCreatedAtTo(to);
        filter.setPageSize(25);
        filter.setPageNumber(1);
        filter.setSortBy("amount");
        filter.setSortDirection(Sort.Direction.ASC);

        Payment payment = Payment.builder()
                .inquiryRefId(inquiryRefId)
                .status(Payment.Status.APPROVED)
                .createdAt(Instant.now())
                .build();

        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));
        Pageable expectedPageable = PageRequest.of(1, 25, Sort.by(Sort.Direction.ASC, "amount"));

        when(paymentRepository.findAll(any(Specification.class), eq(expectedPageable)))
                .thenReturn(paymentPage);

        Page<PaymentResponseDto> result = paymentService.findPayments(filter);

        assertNotNull(result);
        verify(paymentRepository).findAll(any(Specification.class), eq(expectedPageable));
    }
}
