package com.iprody.crm.payment_service.api;

import com.iprody.crm.payment_service.model.dto.ErrorResponse;
import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.Instant;
import java.util.UUID;

@RequestMapping("/api/v1/payments")
@Tag(name = "Payment", description = "Payment processing API")
public interface PaymentApi {
    @Operation(
            operationId = "findPayments",
            summary = "Method of receiving payments",
            description = "Returns paginated and filtered list of payments. "
                    + "Supports filtering by status,"
                    + " date range "
                    + "(createdBefore/createdAfter, createdStart/createdEnd or exact date),"
                    + " and sorting by field (default: createdAt DESC)",
            parameters = {
                    @Parameter(
                            name = "X-Trace-Id",
                            description = "Trace ID",
                            required = false,
                            example = "e75d320c-4eb0-4da8-8038-37e8c6f5335a",
                            in = ParameterIn.HEADER)
            },
            tags = {"Payment"},
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Paginated list of payments",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(
                                            type = "object",
                                            example = """
                                                    {
                                                      "content": [
                                                        {
                                                          "id": "123e4567-e89b-12d3-a456-426614174000",
                                                          "amount": 100.50,
                                                          "currency": "USD"
                                                        }
                                                      ],
                                                      "pageable": {
                                                        "pageNumber": 0,
                                                        "pageSize": 20
                                                      },
                                                      "totalElements": 1,
                                                      "totalPages": 1
                                                    }""",
                                            implementation = Page.class
                                    ),
                                    array = @ArraySchema(
                                            schema = @Schema(
                                                    implementation = PaymentResponseDto.class
                                            )
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Incorrect input data (validation)",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Payment not found",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "status": 404,
                                                      "message": "Not Found: Resource not found",
                                                      "details": "Payment with ID\s
                                                        '123e4567-e89b-12d3-a456-426614174000' does not exist"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal Server Error",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "status": 500,
                                                      "message": "Internal Server Error: Unexpected condition",
                                                      "details": "Database connection timeout (retry after 5s)"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    @PageableAsQueryParam
    @GetMapping
    default Page<PaymentResponseDto> findPayments(
            @Parameter(description = "Filter by inquiry reference GUID",
                    example = "65d193df-d438-4874-8916-475434c75830")
            @RequestParam(required = false)
            UUID inquiryRefGuid,

            @Parameter(description = "Filter by payment status",
                    example = "APPROVED")
            @RequestParam(required = false)
            Payment.Status status,

            @Parameter(description = "Return records created AFTER this date (exclusive)",
                    example = "2022-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant createdAfter,

            @Parameter(description = "Return records created BEFORE this date (exclusive)",
                    example = "2023-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant createdBefore,

            @Parameter(description = "Filter by start of creation date range (inclusive),"
                    + "Must be used with createdEnd",
                    example = "2022-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant createdStart,

            @Parameter(description = "Filter by end of creation date range (inclusive),"
                    + "must be used with createdStart",
                    example = "2023-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant createdEnd,

            @Parameter(description = "Filter by exact creation date,"
                    + "(mutually exclusive with other date filters)",
                    example = "2023-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant createdExact,

            @Parameter(hidden = true)
            @PageableDefault(
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) throws BadRequestException {
        throw new UnsupportedOperationException("Method must be implemented");
    }

    @Operation(
            operationId = "findPaymentByGuid",
            summary = "Get payment details by GUID",
            description = "Returns payment details by its unique GUID",
            parameters = {
                    @Parameter(
                            name = "X-Trace-Id",
                            description = "Trace ID",
                            required = false,
                            example = "e75d320c-4eb0-4da8-8038-37e8c6f5335a",
                            in = ParameterIn.HEADER)
            },
            tags = {"Payment"},
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful operation. Returns payment details",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = PaymentResponseDto.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "id": "123e4567-e89b-12d3-a456-426614174000",
                                                      "inquiryRefId": "65d193df-d438-4874-8916-475434c75830",
                                                      "amount": 100.50,
                                                      "currency": "USD",
                                                      "status": "COMPLETED",
                                                      "createdAt": "2023-01-01T00:00:00Z",
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Incorrect input data (validation)",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Payment not found",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "status": 404,
                                                      "message": "Not Found: Resource not found",
                                                      "details": "Payment with ID\s
                                                        '123e4567-e89b-12d3-a456-426614174000' does not exist"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    @GetMapping("/{guid}")
    default PaymentResponseDto findPaymentByGuid(
            @Parameter(description = "Payment GUID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID guid) {
        throw new UnsupportedOperationException(
                "Default implementation is not allowed. Override this method in the actual service."
        );
    }

    @Operation(
            operationId = "createPayment",
            summary = "Create new payment",
            description = "Creates a new payment transaction with provided details. "
                    + "Returns created payment data",
            parameters = {
                    @Parameter(
                            name = "X-Trace-Id",
                            description = "Trace ID",
                            required = false,
                            example = "e75d320c-4eb0-4da8-8038-37e8c6f5335a",
                            in = ParameterIn.HEADER)
            },
            tags = {"Payment"},
            requestBody = @RequestBody(
                    description = "Payment creation data",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PaymentRequestDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "inquiryRefId": "65d193df-d438-4874-8916-475434c75830",
                                              "amount": 150.75,
                                              "currency": "USD",
                                              "note": "Payment to create"
                                            }"""
                            )
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Payment successfully created",
                            headers = @Header(
                                    name = "Location",
                                    description = "URI of the created payment",
                                    schema = @Schema(
                                            type = "string",
                                            example = "/api/payments/123e4567-e89b-12d3-a456-426614174000"
                                    )
                            ),
                            content = {
                                    @Content(
                                            mediaType = "application/json",
                                            schema = @Schema(implementation = PaymentResponseDto.class),
                                            examples = @ExampleObject(
                                                    value = """
                                                            {
                                                              "id": "123e4567-e89b-12d3-a456-426614174000",
                                                              "inquiryRefId": "65d193df-d438-4874-8916-475434c75830",
                                                              "amount": 150.75,
                                                              "currency": "USD",
                                                              "status": "RECEIVED",
                                                              "createdAt": "2023-01-01T00:00:00Z",
                                                            }"""
                                            )
                                    )
                            }),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid input data (validation)",
                            content = {
                                    @Content(
                                            mediaType = "application/json",
                                            schema = @Schema(implementation = ErrorResponse.class),
                                            examples = @ExampleObject(
                                                    value = """
                                                            {
                                                              "status": 400,
                                                              "message": "Bad Request: Invalid input data ",
                                                              "details": "Invalid input data"
                                                            }"""
                                            )
                                    )
                            })
            }
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    default PaymentResponseDto createPayment(
            @Valid @org.springframework.web.bind.annotation.RequestBody PaymentRequestDto paymentCreateDto
    ) {
        throw new UnsupportedOperationException("Method must be implemented");
    }

    @Operation(
            operationId = "deletePayment",
            summary = "Delete payment by GUID",
            description = "Deletes payment by its GUID. Returns no content.",
            parameters = {
                    @Parameter(
                            name = "X-Trace-Id",
                            description = "Trace ID",
                            required = false,
                            example = "e75d320c-4eb0-4da8-8038-37e8c6f5335a",
                            in = ParameterIn.HEADER)
            },
            tags = {"Payment"},
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Payment successfully deleted",
                            content = @Content(schema = @Schema(hidden = true))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Payment not found",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            value = "{\"status\": 404, \"message\": \"Payment not found\"}"
                                    )
                            )
                    )
            }
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{guid}")
    default void delete(
            @Parameter(description = "Payment GUID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID guid
    ) {
        throw new UnsupportedOperationException("Method must be implemented");
    }
}
