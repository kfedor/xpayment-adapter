package com.iprody.crm.payment_service.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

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
        String details
) {

}
