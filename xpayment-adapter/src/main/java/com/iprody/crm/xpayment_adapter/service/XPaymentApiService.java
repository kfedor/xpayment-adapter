package com.iprody.crm.xpayment_adapter.service;

import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

@Validated
public interface XPaymentApiService {

    ChargeResponseDTO initiatePayment(@Valid PaymentInitiationRequestDTO requestDTO);
}
