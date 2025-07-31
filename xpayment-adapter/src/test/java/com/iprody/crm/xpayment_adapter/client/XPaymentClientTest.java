package com.iprody.crm.xpayment_adapter.client;

import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.dto.enums.ChargeStatus;
import com.iprody.crm.xpayment_adapter.exceptions.ChargeFailedException;
import com.iprody.crm.xpayment_adapter.properties.XPaymentApiProperties;
import com.iprody.crm.xpayment_adapter.test_util.DtoFactoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.function.Function;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class XPaymentClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private XPaymentApiProperties properties;

    @Mock
    private XPaymentApiProperties.Headers headers;

    @InjectMocks
    private XPaymentClient xPaymentClient;

    @Test
    void createChargeShouldReturnChargeResponseDtoWhenApiReturnsSuccess() {
        ChargeRequestDTO chargeRequest = DtoFactoryTest.createChargeRequest();
        ChargeResponseDTO expectedChargeResponse = DtoFactoryTest.createChargeResponse();

        mockXPaymentApiProperties();

        mockWebClientRequestChain();
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ChargeResponseDTO.class)).thenReturn(Mono.just(expectedChargeResponse));

        ChargeResponseDTO actualChargeResponse = xPaymentClient.createCharge(chargeRequest);

        assertThat(actualChargeResponse).isNotNull();
        assertThat(actualChargeResponse.getAmount()).isEqualByComparingTo("111.22");
        assertThat(actualChargeResponse.getCurrency()).isEqualTo("USD");
        assertThat(actualChargeResponse.getCustomer()).isEqualTo("Test Customer");
        assertThat(actualChargeResponse.getOrder()).isEqualTo("Test Order");
        assertThat(actualChargeResponse.getReceiptEmail()).isEqualTo("test@email.com");
        assertThat(actualChargeResponse.getStatus()).isEqualTo(ChargeStatus.PROCESSING);
    }

    @Test
    void createChargeShouldThrowExceptionWhenXPaymentApiReturnsError() {
        ChargeRequestDTO chargeRequest = DtoFactoryTest.createChargeRequest();

        mockXPaymentApiProperties();

        mockWebClientRequestChain();

        when(responseSpec.onStatus(any(), any()))
                .thenAnswer(invocation -> {
                    var errorHandler = invocation.getArgument(1, Function.class);
                    ClientResponse fakeResponse = mock(ClientResponse.class);
                    when(fakeResponse.statusCode()).thenReturn(HttpStatus.BAD_REQUEST);
                    when(fakeResponse.bodyToMono(String.class)).thenReturn(Mono.just("Payment provider is unavailable."));
                    var monoError = (Mono<?>) errorHandler.apply(fakeResponse);
                    when(responseSpec.bodyToMono(ChargeResponseDTO.class)).thenReturn((Mono<ChargeResponseDTO>) monoError);
                    return responseSpec;
                });

        assertThatThrownBy(() -> xPaymentClient.createCharge(chargeRequest))
                .isInstanceOf(ChargeFailedException.class)
                .hasMessageContaining("X Payment API error: Payment provider is unavailable.");
    }

    private void mockXPaymentApiProperties() {
        when(properties.getChargeEndpoint()).thenReturn("/charges");
        when(properties.getHeaders()).thenReturn(headers);
        when(headers.getAuthorization()).thenReturn("Authorization");
        when(headers.getAccount()).thenReturn("X-Pay-Account");
        when(properties.getBasicAuthHeader()).thenReturn("Basic Auth");
        when(properties.getAccountId()).thenReturn("Account token");
    }

    private void mockWebClientRequestChain() {
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/charges")).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(MediaType.APPLICATION_JSON)).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Basic Auth")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("X-Pay-Account", "Account token")).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }
}
