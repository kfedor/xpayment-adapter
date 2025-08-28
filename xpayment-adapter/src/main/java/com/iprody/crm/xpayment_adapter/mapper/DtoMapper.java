package com.iprody.crm.xpayment_adapter.mapper;

import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface DtoMapper {

    @Named("toString")
    static String toString(BigDecimal value) {
        return value != null ? value.toString() : null;
    }

    @Mapping(target = "amount", source = "amount", qualifiedByName = "toString")
    ChargeRequestDTO toChargeRequestDTO(PaymentInitiationRequestDTO request);

    @Mapping(target = "guid", source = "requestDtoGuid")
    @Mapping(target = "inquiryRefId", source = "requestDtoInquiryRefId")
    @Mapping(target = "amount", source = "response.amount")
    @Mapping(target = "currency", source = "response.currency")
    @Mapping(target = "transactionRefId", source = "response.id")
    @Mapping(target = "status", source = "response.status")
    PaymentInitiationResponseDTO toResponseDTO(ChargeResponseDTO response, UUID requestDtoGuid, UUID requestDtoInquiryRefId);
}