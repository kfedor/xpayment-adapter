package com.iprody.crm.xpayment_adapter.dto;

public record ChargeRequestDTO(String amount, String currency, String customer, String order, String receiptEmail) {

}
