package com.github.kfedor.xpayment.adapter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Base64;

@Getter
@Setter
@ConfigurationProperties(prefix = "xpayment.api")
public class XPaymentApiProperties {

    private String baseUrl;
    private String username;
    private String password;
    private String accountId;
    private String chargeEndpoint;
    private String chargeStatusEndpoint;
    private Headers headers;

    public String getBasicAuthHeader() {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }

    @Getter
    @Setter
    public static class Headers {
        private String authorization;
        private String account;
    }
}