package com.github.kfedor.xpayment.adapter.config.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

import java.net.URI;
import java.util.Set;

@Slf4j
public final class WebClientTracingLoggingFilter {

    private static final Set<String> SENSITIVE = Set.of(
            HttpHeaders.AUTHORIZATION.toLowerCase(),
            HttpHeaders.COOKIE.toLowerCase(),
            HttpHeaders.SET_COOKIE.toLowerCase()
    );

    private WebClientTracingLoggingFilter() {
    }

    public static ExchangeFilterFunction withTracingAndLogging(String traceHeaderName,
                                                               String mdcTraceKey,
                                                               String serviceName) {
        return (request, next) -> {
            String traceId = MDC.get(mdcTraceKey);
            ClientRequest tracedRequest = addTraceHeader(request, traceHeaderName, traceId);

            logRequest(tracedRequest, serviceName, traceId);

            return next.exchange(tracedRequest)
                    .doOnError(ex -> logError(tracedRequest, traceId, ex))
                    .map(response -> {
                        logResponse(response, tracedRequest.url(), traceId);
                        return response;
                    });
        };
    }

    private static ClientRequest addTraceHeader(ClientRequest request,
                                                String traceHeaderName,
                                                String traceId) {
        if (traceId == null || traceId.isBlank()) {
            return request;
        }
        return ClientRequest.from(request)
                .header(traceHeaderName, traceId)
                .build();
    }

    private static void logRequest(ClientRequest request, String service, String traceId) {
        if (log.isTraceEnabled()) {
            log.trace("Outgoing request: service={}, method={}, url={}, traceId={}, headers={}",
                    service, request.method(), request.url(), traceId, masked(request.headers()));
        } else if (log.isInfoEnabled()) {
            log.info("Outgoing request: service={}, method={}, url={}, traceId={}",
                    service, request.method(), request.url(), traceId);
        }
    }

    private static void logResponse(ClientResponse response, URI url, String traceId) {
        log.info("Outgoing response: status={}, url={}, traceId={}",
                response.statusCode().value(), url, traceId);
    }

    private static void logError(ClientRequest req, String traceId, Throwable ex) {
        log.error("Outgoing call FAILED: method={}, url={}, traceId={}, error={}",
                req.method(), req.url(), traceId, ex.toString());
    }

    private static HttpHeaders masked(HttpHeaders src) {
        HttpHeaders safe = new HttpHeaders();
        src.forEach((k, v) -> {
            if (SENSITIVE.contains(k.toLowerCase())) {
                safe.set(k, "***");
            } else {
                safe.put(k, v);
            }
        });
        return safe;
    }

}
