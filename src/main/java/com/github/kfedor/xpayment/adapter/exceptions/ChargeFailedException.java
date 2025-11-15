package com.github.kfedor.xpayment.adapter.exceptions;

public class ChargeFailedException extends RuntimeException {

    public ChargeFailedException(String message) {
        super(message);
    }

    public ChargeFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
