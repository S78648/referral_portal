package com.portal.referralportal.util;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Around(
            "execution(* com.portal.referralportal.controller..*(..)) || " +
                    "execution(* com.portal.referralportal.service..*(..))"
    )
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();
        String args = Arrays.toString(joinPoint.getArgs());

        long start = System.currentTimeMillis();
        logger.info("➡️ Entering {} with args {}", methodName, args);

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;

            logger.info("✅ Exiting {} | Duration: {} ms | ResultType={}",
                    methodName,
                    duration,
                    result != null ? result.getClass().getSimpleName() : "null"
            );

            return result;

        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;

            logger.error("💥 Exception in {} | Duration: {} ms | Message: {}",
                    methodName,
                    duration,
                    ex.getMessage()
            );

            throw ex;
        }
        // ❌ DO NOT CLEAR MDC HERE — filter handles it
    }
}
