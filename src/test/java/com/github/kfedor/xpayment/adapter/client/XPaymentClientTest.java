package com.github.kfedor.xpayment.adapter.client;

import com.github.kfedor.xpayment.adapter.dto.ChargeRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.exceptions.ChargeFailedException;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.test_util.DtoFactoryTest;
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

import java.util.UUID;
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
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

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

        when(properties.getChargeEndpoint()).thenReturn("/charges");
        mockXPaymentApiProperties();

        mockWebClientRequestChain();
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ChargeResponseDTO.class)).thenReturn(Mono.just(expectedChargeResponse));

        ChargeResponseDTO actualChargeResponse = xPaymentClient.createCharge(chargeRequest);

        assertThat(actualChargeResponse).isNotNull();
        assertThat(actualChargeResponse.getAmount()).isEqualByComparingTo(expectedChargeResponse.getAmount());
        assertThat(actualChargeResponse.getCurrency()).isEqualTo(expectedChargeResponse.getCurrency());
        assertThat(actualChargeResponse.getCustomer()).isEqualTo(expectedChargeResponse.getCustomer());
        assertThat(actualChargeResponse.getOrder()).isEqualTo(expectedChargeResponse.getOrder());
        assertThat(actualChargeResponse.getReceiptEmail()).isEqualTo(expectedChargeResponse.getReceiptEmail());
        assertThat(actualChargeResponse.getStatus()).isEqualTo(expectedChargeResponse.getStatus());
    }

    @Test
    void createChargeShouldThrowExceptionWhenXPaymentApiReturnsError() {
        ChargeRequestDTO chargeRequest = DtoFactoryTest.createChargeRequest();

        when(properties.getChargeEndpoint()).thenReturn("/charges");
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

    @Test
    void getChargeByIdShouldReturnChargeResponseDtoByIdWhenItExists() {
        ChargeResponseDTO expectedResponse = DtoFactoryTest.createChargeResponse();
        UUID chargeId = expectedResponse.getId();

        when(properties.getChargeStatusEndpoint()).thenReturn("/charges/{id}");
        mockXPaymentApiProperties();

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/charges/{id}", chargeId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("Authorization", "Basic Auth")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-Pay-Account", "Account token")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ChargeResponseDTO.class)).thenReturn(Mono.just(expectedResponse));

        ChargeResponseDTO actualResponse = xPaymentClient.getChargeById(chargeId);

        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void getChargeByIdShouldThrowExceptionWhenXPaymentApiReturnsError() {
        UUID chargeId = UUID.randomUUID();

        when(properties.getChargeStatusEndpoint()).thenReturn("/charges/{id}");
        mockXPaymentApiProperties();

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/charges/{id}", chargeId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("Authorization", "Basic Auth")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-Pay-Account", "Account token")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.onStatus(any(), any()))
                .thenAnswer(invocation -> {
                    Function<ClientResponse, Mono<? extends Throwable>> errorHandler = invocation.getArgument(1);
                    ClientResponse fakeResponse = mock(ClientResponse.class);
                    when(fakeResponse.statusCode()).thenReturn(HttpStatus.BAD_REQUEST);
                    when(fakeResponse.bodyToMono(String.class)).thenReturn(Mono.just("Payment provider is unavailable."));
                    Mono<?> monoError = errorHandler.apply(fakeResponse);
                    when(responseSpec.bodyToMono(ChargeResponseDTO.class)).thenReturn((Mono<ChargeResponseDTO>) monoError);
                    return responseSpec;
                });

        assertThatThrownBy(() -> xPaymentClient.getChargeById(chargeId))
                .isInstanceOf(ChargeFailedException.class)
                .hasMessageContaining("X Payment API error: Payment provider is unavailable.");
    }

    private void mockXPaymentApiProperties() {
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
