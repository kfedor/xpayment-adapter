package com.iprody.crm.payment_service.exception.error;

import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<String> details;

    public ValidationException(
            final String message,
            final List<String> details
    ) {
        super(message);
        this.details = details;
    }

}
