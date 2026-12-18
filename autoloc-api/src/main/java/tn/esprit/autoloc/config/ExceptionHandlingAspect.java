package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Atelier 10, TP 03 : trace des exceptions levées par la couche service.
 * L'exception continue sa route jusqu'au GlobalExceptionHandler, qui construit la réponse HTTP.
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", throwing = "ex")
    public void apresException(JoinPoint joinPoint, Throwable ex) {
        log.error("[@AfterThrowing] {} a levé {} : {}",
                joinPoint.getSignature().toShortString(), ex.getClass().getSimpleName(), ex.getMessage());
    }
}
