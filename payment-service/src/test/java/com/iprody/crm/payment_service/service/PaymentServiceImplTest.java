package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import com.iprody.crm.payment_service.exception.error.ResourceNotFoundException;
import com.iprody.crm.payment_service.mapper.PaymentMapper;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Mock
    private ApplicationPropertiesConfig propertiesConfig;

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
    void findByGuid_WhenPaymentNotExists_ShouldThrowResourceNotFoundException() {
        UUID guid = UUID.randomUUID();
        when(paymentRepository.findById(guid)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.findByGuid(guid),
                "Expected ResourceNotFoundException when payment not found"
        );

        assertEquals(
                "Payment not found for GUID " + guid,
                exception.getMessage() + " " + exception.getResourceId(),
                "Exception message should contain GUID"
        );
        verify(paymentRepository).findById(guid);
        verifyNoInteractions(paymentMapper);
    }

}
