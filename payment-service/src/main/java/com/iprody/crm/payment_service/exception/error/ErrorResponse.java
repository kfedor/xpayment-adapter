package com.iprody.crm.payment_service.exception.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "API Error Model")
public record ErrorResponse(
        @Schema(
                description = "Human-readable error message",
                example = "Bad Request: Invalid input data"
        )
        String message,

        @Schema(
                description = "Detailed error information (optional)",
                example = "Field 'amount' must be a positive"
        )
        List<String> details,

        @Schema(description = "GUID запрашиваемого ресурса, если применимо")
        UUID resourceId
) {
    public static ErrorResponse of(
            final String message,
            final String... details
    ) {
        return new ErrorResponse(message, List.of(details), null);
    }

    public static ErrorResponse of(
            final String message,
            final List<String> details
    ) {
        return new ErrorResponse(message, details, null);
    }

    public static ErrorResponse of(
            final String message,
            final UUID resourceId
    ) {
        return new ErrorResponse(message, List.of(), resourceId);
    }
}
