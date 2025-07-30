package com.iprody.crm.xpayment_adapter.exceptions;

public class ChargeFailedException extends RuntimeException {

    public ChargeFailedException(String message) {
        super(message);
    }

    public ChargeFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
