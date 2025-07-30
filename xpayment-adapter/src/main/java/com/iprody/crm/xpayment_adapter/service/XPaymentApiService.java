package com.iprody.crm.xpayment_adapter.service;

import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;

public interface XPaymentApiService {

    ChargeResponseDTO initiatePayment(PaymentInitiationRequestDTO requestDTO);
}
