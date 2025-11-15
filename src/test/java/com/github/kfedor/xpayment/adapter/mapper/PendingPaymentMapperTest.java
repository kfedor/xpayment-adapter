package com.github.kfedor.xpayment.adapter.mapper;

import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.entity.PendingPaymentEntity;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PendingPaymentMapperTest {

    private final PendingPaymentMapper mapper = Mappers.getMapper(PendingPaymentMapper.class);

    @Test
    void toPendingPaymentEntity() {
        ChargeResponseDTO chargeResponse = DtoFactoryTest.createChargeResponse();
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();

        PendingPaymentEntity pendingPaymentEntity = mapper.toPendingPaymentEntity(chargeResponse, request);

        assertThat(pendingPaymentEntity).isNotNull();
        assertThat(pendingPaymentEntity.getChargeId()).isEqualTo(chargeResponse.getId());
        assertThat(pendingPaymentEntity.getGuid()).isEqualTo(request.guid());
        assertThat(pendingPaymentEntity.getInquiryRefId()).isEqualTo(request.inquiryRefId());
        assertThat(pendingPaymentEntity.getStatus()).isEqualTo(chargeResponse.getStatus().toString());
    }
}