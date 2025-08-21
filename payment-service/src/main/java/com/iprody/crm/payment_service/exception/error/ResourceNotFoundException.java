package com.iprody.crm.payment_service.exception.error;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ResourceNotFoundException extends RuntimeException {
    private final UUID resourceId;

    public ResourceNotFoundException(
            final String message,
            final UUID resourceId
    ) {
        super(message);
        this.resourceId = resourceId;
    }

}
