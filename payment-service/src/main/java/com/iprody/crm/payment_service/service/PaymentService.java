package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface PaymentService {

    PaymentResponseDto createPayment(PaymentRequestDto dto);

    PaymentResponseDto findByGuid(UUID guid);

    Page<PaymentResponseDto> findPayments(
             UUID inquiryRefGuid,
             Payment.Status status,
             Instant createdAfter,
             Instant createdBefore,
             Instant createdStart,
             Instant createdEnd,
             Instant createdExact,
             Pageable pageable
    ) throws BadRequestException;

    void delete(UUID guid);
}
