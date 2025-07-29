package com.iprody.crm.payment_service.service;

import com.iprody.crm.payment_service.model.dto.PaymentFilterRequest;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.dto.PaymentUpdateRequestDto;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface PaymentService {

    PaymentResponseDto createPayment(PaymentRequestDto dto);

    PaymentResponseDto findByGuid(UUID guid);

    Page<PaymentResponseDto> findPayments(PaymentFilterRequest filter);

    PaymentResponseDto updatePayment(UUID guid, PaymentUpdateRequestDto dto);

    void delete(UUID guid);
}
