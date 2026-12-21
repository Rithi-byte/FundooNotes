package com.fundoonotes.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

// Measures how long each controller call takes; slow calls are logged as warnings
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final long SLOW_MS = 500;

    @Around("execution(* com.fundoonotes.controller..*(..))")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long took = System.currentTimeMillis() - start;
            if (took > SLOW_MS) {
                log.warn("{} took {} ms", joinPoint.getSignature().toShortString(), took);
            } else {
                log.debug("{} took {} ms", joinPoint.getSignature().toShortString(), took);
            }
        }
    }
}
