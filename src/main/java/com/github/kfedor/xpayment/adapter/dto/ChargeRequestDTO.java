package com.github.kfedor.xpayment.adapter.dto;

import java.util.UUID;

public record ChargeRequestDTO(String amount, String currency, String customer, UUID order, String receiptEmail) {

}
