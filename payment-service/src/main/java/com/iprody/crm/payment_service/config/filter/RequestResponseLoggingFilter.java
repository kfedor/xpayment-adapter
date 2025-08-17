package com.iprody.crm.payment_service.config.filter;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private final ApplicationPropertiesConfig propertiesConfig;

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain
    ) throws ServletException, IOException {

        String traceId =
                request.getHeader(propertiesConfig.getTraceIdHeaderName());
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
        }

        MDC.put(propertiesConfig.getTraceIdLabelName(), traceId);
        response.setHeader(propertiesConfig.getTraceIdHeaderName(), traceId);

        try {
            log.info(
                    "Incoming request: {} {} [traceId={}]",
                    request.getMethod(),
                    request.getRequestURI(),
                    traceId
            );
            filterChain.doFilter(request, response);
        } finally {
            log.info(
                    "Outgoing response: status={} [traceId={}]",
                    response.getStatus(),
                    traceId
            );
            MDC.remove(propertiesConfig.getTraceIdLabelName());
        }
    }
}
