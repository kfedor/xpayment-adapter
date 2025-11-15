package com.github.kfedor.xpayment.adapter.mapper;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PendingPaymentMapper {

    @Mapping(target = "chargeId", source = "chargeResponseDTO.id")
    @Mapping(target = "guid", source = "requestDTO.guid")
    @Mapping(target = "inquiryRefId", source = "requestDTO.inquiryRefId")
    @Mapping(target = "status", source = "chargeResponseDTO.status")
    @Mapping(target = "createdAt", expression = "java(java.time.Instant.now())")
    PendingPaymentEntity toPendingPaymentEntity(
            ChargeResponseDTO chargeResponseDTO,
            PaymentInitiationRequestDTO requestDTO);
}
