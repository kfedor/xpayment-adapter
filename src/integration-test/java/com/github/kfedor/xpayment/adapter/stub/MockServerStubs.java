package com.github.kfedor.xpayment.adapter.stub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;

public final class MockServerStubs {

    private MockServerStubs() {
    }

    public static void stubCreateChargeProcessing(MockServerClient client,
                                                  XPaymentApiProperties props,
                                                  Object bodyPojo,
                                                  ObjectMapper objectMapper) {
        client.when(HttpRequest.request()
                        .withMethod("POST")
                        .withPath(props.getChargeEndpoint()))
                .respond(json200(bodyPojo, objectMapper));
    }

    public static void stubGetChargeById(MockServerClient client,
                                         XPaymentApiProperties props,
                                         String id,
                                         Object bodyPojo,
                                         ObjectMapper objectMapper) {
        String path = props.getChargeStatusEndpoint().replace("{id}", id);
        client.when(HttpRequest.request()
                        .withMethod("GET")
                        .withPath(path))
                .respond(json200(bodyPojo, objectMapper));
    }

    private static HttpResponse json200(Object pojo, ObjectMapper objectMapper) {
        try {
            return HttpResponse.response()
                    .withStatusCode(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(objectMapper.writeValueAsString(pojo));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}