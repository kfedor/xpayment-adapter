package com.iprody.crm.payment_service.model.dto;

import com.iprody.crm.payment_service.model.entity.Payment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFilterRequest {

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MID_PAGE_SIZE = 25;
    public static final int LARGE_PAGE_SIZE = 50;
    public static final int DEFAULT_PAGE_NUMBER = 0;

    private UUID guid;
    private UUID inquiryRefId;
    private Payment.Status status;
    private Instant createdAtFrom;
    private Instant createdAtTo;
    private Instant exactCreatedAt;
    private Integer pageSize = DEFAULT_PAGE_SIZE;
    private Integer pageNumber = DEFAULT_PAGE_NUMBER;
    private String sortBy = "createdAt";
    private Sort.Direction sortDirection = Sort.Direction.DESC;
}
