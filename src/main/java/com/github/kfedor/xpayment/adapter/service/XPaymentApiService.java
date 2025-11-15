package com.github.kfedor.xpayment.adapter.service;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

@Validated
public interface XPaymentApiService {

    ChargeResponseDTO initiatePayment(@Valid PaymentInitiationRequestDTO requestDTO);
}
