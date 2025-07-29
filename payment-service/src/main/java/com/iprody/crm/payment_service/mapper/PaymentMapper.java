package com.iprody.crm.payment_service.mapper;

import com.iprody.crm.payment_service.model.dto.PaymentRequestDto;
import com.iprody.crm.payment_service.model.dto.PaymentResponseDto;
import com.iprody.crm.payment_service.model.dto.PaymentUpdateRequestDto;
import com.iprody.crm.payment_service.model.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface PaymentMapper {

    PaymentResponseDto toDto(Payment payment);

    @Mapping(target = "transactionRefId", ignore = true)
    @Mapping(target = "note", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Payment toEntity(PaymentResponseDto paymentResponseDto);

    @Mapping(target = "guid", ignore = true)
    @Mapping(target = "transactionRefId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Payment toEntity(PaymentRequestDto paymentRequestDto);

    @Mapping(target = "guid", ignore = true)
    @Mapping(target = "transactionRefId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Payment updateFromDto(@MappingTarget Payment entity,
                          PaymentUpdateRequestDto dto);
}
