package com.github.kfedor.xpayment.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.base.AbstractIT;
import com.github.kfedor.xpayment.adapter.dto.PaymentInitiationRequestDTO;
import com.github.kfedor.xpayment.adapter.dto.enums.ChargeStatus;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.util.TestData;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.matchers.Times;
import org.mockserver.model.Header;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.UUID;

import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;
import static org.mockserver.verify.VerificationTimes.exactly;

public class HeadersToExternalApiIT extends AbstractIT {

    private static final String INPUT_TOPIC = "payment.initiated";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private XPaymentApiProperties xPaymentApiProperties;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldSendAuthAndAccountHeadersOnChargeRequest() throws Exception {
        UUID guid = UUID.randomUUID();
        UUID inquiry = UUID.randomUUID();
        PaymentInitiationRequestDTO requestDTO = TestData.paymentInit(guid, inquiry);

        MockServerClient mockServerClient = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());

        String responseJson = objectMapper.writeValueAsString(
                new java.util.LinkedHashMap<String, Object>() {{
                    put("id", UUID.randomUUID().toString());
                    put("order", requestDTO.order().toString());
                    put("status", ChargeStatus.PROCESSING.name());
                    put("amount", requestDTO.amount().toString());
                    put("currency", requestDTO.currency());
                }}
        );

        mockServerClient
                .when(
                        HttpRequest.request()
                                .withMethod("POST")
                                .withPath(xPaymentApiProperties.getChargeEndpoint()),
                        Times.exactly(1)
                )
                .respond(
                        HttpResponse.response()
                                .withStatusCode(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody(responseJson)
                );

        kafkaTemplate.send(INPUT_TOPIC, guid.toString(), requestDTO);

        String expectedAuthHeaderName = xPaymentApiProperties.getHeaders().getAuthorization();
        String expectedAuthHeaderValue = xPaymentApiProperties.getBasicAuthHeader();
        String expectedAccountHeaderName = xPaymentApiProperties.getHeaders().getAccount();
        String expectedAccountHeaderValue = xPaymentApiProperties.getAccountId();

        await().atMost(ofSeconds(15)).untilAsserted(() ->
                mockServerClient.verify(
                        HttpRequest.request()
                                .withMethod("POST")
                                .withPath(xPaymentApiProperties.getChargeEndpoint())
                                .withHeader(new Header(expectedAuthHeaderName, expectedAuthHeaderValue))
                                .withHeader(new Header(expectedAccountHeaderName, expectedAccountHeaderValue)),
                        exactly(1)
                )
        );
    }
}