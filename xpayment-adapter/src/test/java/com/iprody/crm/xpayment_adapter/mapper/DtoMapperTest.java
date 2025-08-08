package com.iprody.crm.xpayment_adapter.mapper;

import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.PaymentInitiationResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class DtoMapperTest {

    private final DtoMapper mapper = Mappers.getMapper(DtoMapper.class);

    @Test
    void shouldMapToChargeRequestDto() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();

        ChargeRequestDTO chargeRequestDTO = mapper.toChargeRequestDTO(request);

        assertThat(chargeRequestDTO).isNotNull();
        assertThat(chargeRequestDTO.amount()).isEqualTo(request.amount().toString());
        assertThat(chargeRequestDTO.currency()).isEqualTo(request.currency());
        assertThat(chargeRequestDTO.customer()).isEqualTo(request.customer());
        assertThat(chargeRequestDTO.order()).isEqualTo(request.order());
        assertThat(chargeRequestDTO.receiptEmail()).isEqualTo(request.receiptEmail());
    }

    @Test
    void shouldMapToPaymentInitiationResponseDto() {
        PaymentInitiationRequestDTO request = DtoFactoryTest.createRequest();
        ChargeResponseDTO chargeResponse = DtoFactoryTest.createChargeResponse();

        PaymentInitiationResponseDTO paymentInitiationResponseDTO = mapper.toResponseDTO(chargeResponse, request.guid(), request.inquiryRefId());

        assertThat(paymentInitiationResponseDTO).isNotNull();
        assertThat(paymentInitiationResponseDTO.guid()).isEqualTo(request.guid());
        assertThat(paymentInitiationResponseDTO.inquiryRefId()).isEqualTo(request.inquiryRefId());
        assertThat(paymentInitiationResponseDTO.amount()).isEqualTo(chargeResponse.getAmount());
        assertThat(paymentInitiationResponseDTO.currency()).isEqualTo(chargeResponse.getCurrency());
        assertThat(paymentInitiationResponseDTO.transactionRefId()).isEqualTo(chargeResponse.getId());
        assertThat(paymentInitiationResponseDTO.status()).isEqualTo(ChargeStatus.PROCESSING);
    }
}
