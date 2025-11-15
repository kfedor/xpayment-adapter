package com.github.kfedor.xpayment.adapter.health.component;

import com.github.kfedor.xpayment.adapter.health.components.XPaymentApiHealthComponent;
import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.properties.XPaymentApiProperties;
import com.github.kfedor.xpayment.adapter.properties.health.XPaymentHealthProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class XPaymentApiHealthComponentTest {

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;
    @Mock
    private XPaymentApiProperties xPaymentApiProperties;
    @Mock
    private XPaymentApiProperties.Headers headers;
    @Mock
    private XPaymentHealthProperties xPaymentHealthProperties;

    @InjectMocks
    private XPaymentApiHealthComponent component;

    @Test
    void checkShouldReturnUPWhenRemoteCallSucceeds() {
        when(xPaymentHealthProperties.getName()).thenReturn("xpayment-api");
        when(xPaymentHealthProperties.getProbePath()).thenReturn("/charges/{id}");
        when(xPaymentHealthProperties.getProbeId()).thenReturn("1");

        when(xPaymentApiProperties.getBaseUrl()).thenReturn("http://xpayment-api:8020");
        when(xPaymentApiProperties.getHeaders()).thenReturn(headers);
        when(headers.getAuthorization()).thenReturn("Authorization");
        when(headers.getAccount()).thenReturn("X-Pay-Account");
        when(xPaymentApiProperties.getBasicAuthHeader()).thenReturn("Basic token");
        when(xPaymentApiProperties.getAccountId()).thenReturn("ACC");

        // webclient chain
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(eq("/charges/{id}"), eq("1"))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("Authorization", "Basic token")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-Pay-Account", "ACC")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        // важное отличие: мокать toBodilessEntity(), а не bodyToMono(...)
        when(responseSpec.toBodilessEntity())
                .thenReturn(Mono.just(ResponseEntity.ok().build()));

        ComponentHealth health = component.check();

        assertThat(health.componentName()).isEqualTo("xpayment-api");
        assertThat(health.status()).isEqualTo(Status.UP);
        assertThat(health.details()).containsEntry("base-url", "http://xpayment-api:8020");
        assertThat(health.checkedAt()).isBeforeOrEqualTo(Instant.now());
    }

    @Test
    void checkShouldReturnDOWNWhenRemoteCallFails() {
        when(xPaymentHealthProperties.getName()).thenReturn("xpayment-api");
        when(xPaymentHealthProperties.getProbePath()).thenReturn("/charges/{id}");
        when(xPaymentHealthProperties.getProbeId()).thenReturn("1");

        when(xPaymentApiProperties.getBaseUrl()).thenReturn("http://xpayment-api:8020");
        when(xPaymentApiProperties.getHeaders()).thenReturn(headers);
        when(headers.getAuthorization()).thenReturn("Authorization");
        when(headers.getAccount()).thenReturn("X-Pay-Account");
        when(xPaymentApiProperties.getBasicAuthHeader()).thenReturn("Basic token");
        when(xPaymentApiProperties.getAccountId()).thenReturn("ACC");

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(eq("/charges/{id}"), eq("1"))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("Authorization", "Basic token")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-Pay-Account", "ACC")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity())
                .thenReturn(Mono.error(new RuntimeException("provider down")));

        ComponentHealth health = component.check();

        assertThat(health.status()).isEqualTo(Status.DOWN);
        assertThat(health.details()).containsEntry("base-url", "http://xpayment-api:8020");
        assertThat(health.details()).containsKeys("error", "message", "latencyMs");
    }
}