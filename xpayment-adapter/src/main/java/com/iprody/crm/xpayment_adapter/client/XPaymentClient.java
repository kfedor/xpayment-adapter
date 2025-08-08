package com.iprody.crm.xpayment_adapter.client;

import com.iprody.crm.xpayment_adapter.dto.ChargeRequestDTO;
import com.iprody.crm.xpayment_adapter.dto.ChargeResponseDTO;
import com.iprody.crm.xpayment_adapter.exceptions.ChargeFailedException;
import com.iprody.crm.xpayment_adapter.properties.XPaymentApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class XPaymentClient {

    private final WebClient webClient;
    private final XPaymentApiProperties xPaymentApiProperties;

    public ChargeResponseDTO createCharge(ChargeRequestDTO chargeRequestDTO) {
        log.info("Sending charge request to X Payment API: {}", chargeRequestDTO);

        return webClient.post()
                .uri(xPaymentApiProperties.getChargeEndpoint())
                .contentType(MediaType.APPLICATION_JSON)
                .header(xPaymentApiProperties.getHeaders().getAuthorization(), xPaymentApiProperties.getBasicAuthHeader())
                .header(xPaymentApiProperties.getHeaders().getAccount(), xPaymentApiProperties.getAccountId())
                .bodyValue(chargeRequestDTO)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::handleXPaymentError)
                .bodyToMono(ChargeResponseDTO.class)
                .doOnError(error -> log.error("Error calling X Payment API: {}", error.getMessage()))
                .block();
    }

    private Mono<? extends Throwable> handleXPaymentError(ClientResponse response) {
        return response.bodyToMono(String.class)
                .flatMap(errorBody -> {
                    log.error("X Payment API returned error: {} {}", response.statusCode(), errorBody);
                    return Mono.error(new ChargeFailedException("X Payment API error: " + errorBody));
                });
    }

    public ChargeResponseDTO getChargeById(UUID initialChargeResponseDtoId) {
        log.info("Get charge from X Payment API: {}", initialChargeResponseDtoId);

        return webClient.get()
                .uri(xPaymentApiProperties.getChargeStatusEndpoint(), initialChargeResponseDtoId)
                .header(xPaymentApiProperties.getHeaders().getAuthorization(), xPaymentApiProperties.getBasicAuthHeader())
                .header(xPaymentApiProperties.getHeaders().getAccount(), xPaymentApiProperties.getAccountId())
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::handleXPaymentError)
                .bodyToMono(ChargeResponseDTO.class)
                .doOnError(error -> log.error("Error calling X Payment API (GET): {}", error.getMessage()))
                .block();
    }
}