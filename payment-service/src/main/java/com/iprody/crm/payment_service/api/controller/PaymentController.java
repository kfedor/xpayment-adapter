package com.iprody.crm.payment_service.api.controller;

import com.iprody.crm.payment_service.api.PaymentApi;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import com.iprody.crm.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PaymentController implements PaymentApi {

    private final PaymentService paymentService;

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

        return paymentService.findPayments(
                inquiryRefGuid,
                status,
                createdAfter,
                createdBefore,
                createdStart,
                createdEnd,
                createdExact,
                pageable
        );
    }

    @Override
    public PaymentResponseDto findPaymentByGuid(final UUID guid) {
        return paymentService.findByGuid(guid);
    }

    @Override
    public PaymentResponseDto createPayment(
            final PaymentRequestDto paymentRequestDto) {
        return paymentService.createPayment(paymentRequestDto);
    }

    @Override
    public void delete(final UUID guid) {
        paymentService.delete(guid);
    }

}
