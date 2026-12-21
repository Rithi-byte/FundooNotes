package com.fundoonotes.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/*
Add AOP for logging, metrics, and auditing.
*/
// Logs every service call in one place instead of in each method.
// Only method names are logged, never the arguments, so passwords and OTPs stay out of the log
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("execution(* com.fundoonotes.service..*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.debug("Calling {}", joinPoint.getSignature().toShortString());
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        log.warn("{} failed: {}", joinPoint.getSignature().toShortString(), ex.getMessage());
    }
}
