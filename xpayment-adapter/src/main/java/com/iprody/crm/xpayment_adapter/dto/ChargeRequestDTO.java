package com.iprody.crm.xpayment_adapter.dto;

import java.util.UUID;

public record ChargeRequestDTO(String amount, String currency, String customer, UUID order, String receiptEmail) {

}
