package com.iprody.crm.payment_service.infrastructure.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("execution(* com.iprody.crm.payment_service.api.controller..*(..)) || "
            + "execution(* com.iprody.crm.payment_service.service..*(..)) || "
            + "execution(* com.iprody.crm.payment_service.repository..*(..)) ")
    public Object logServiceCalls(final ProceedingJoinPoint joinPoint)
            throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        log.trace(
                "Entering method: {} with args: {}",
                methodName,
                Arrays.toString(joinPoint.getArgs())
        );

        try {
            Object result = joinPoint.proceed();
            log.trace("Exiting method: {} with result: {}", methodName, result);
            return result;
        } catch (Exception e) {
            log.error("Error in method: {}", methodName, e);
            throw e;
        }
    }
}
