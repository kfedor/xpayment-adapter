package com.github.kfedor.xpayment.adapter.client;

import com.github.kfedor.xpayment.adapter.dto.ChargeRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.ChargeResponseDTO;
import com.github.kfedor.xpayment.adapter.exceptions.ChargeFailedException;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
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
        log.info("Sending charge request to X Payment API.");

        ChargeResponseDTO responseDTO = webClient.post()
                .uri(xPaymentApiProperties.getChargeEndpoint())
                .contentType(MediaType.APPLICATION_JSON)
                .header(xPaymentApiProperties.getHeaders().getAuthorization(), xPaymentApiProperties.getBasicAuthHeader())
                .header(xPaymentApiProperties.getHeaders().getAccount(), xPaymentApiProperties.getAccountId())
                .bodyValue(chargeRequestDTO)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::handleXPaymentError)
                .bodyToMono(ChargeResponseDTO.class)
                .switchIfEmpty(Mono.error(new ChargeFailedException("X Payment API returned empty body")))
                .block();

        log.info("X Payment API response: order={}, status={}, chargeId={}",
                responseDTO.getOrder(), responseDTO.getStatus(), responseDTO.getId());

        return responseDTO;
    }

    private Mono<? extends Throwable> handleXPaymentError(ClientResponse response) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(errorBody -> {
                    log.error("X Payment API returned error: {} {}", response.statusCode(), errorBody);
                    return Mono.error(new ChargeFailedException("X Payment API error: " + errorBody));
                });
    }

    public ChargeResponseDTO getChargeById(UUID initialChargeResponseDtoId) {
        log.info("Requesting charge status for ID={}", initialChargeResponseDtoId);

        return webClient.get()
                .uri(xPaymentApiProperties.getChargeStatusEndpoint(), initialChargeResponseDtoId)
                .header(xPaymentApiProperties.getHeaders().getAuthorization(), xPaymentApiProperties.getBasicAuthHeader())
                .header(xPaymentApiProperties.getHeaders().getAccount(), xPaymentApiProperties.getAccountId())
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::handleXPaymentError)
                .bodyToMono(ChargeResponseDTO.class)
                .switchIfEmpty(Mono.error(new ChargeFailedException("Empty body on getChargeById")))
                .block();
    }
}