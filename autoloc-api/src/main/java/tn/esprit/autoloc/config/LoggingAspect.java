package tn.esprit.autoloc.config;

import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/** Atelier 10, TP 01 : journalisation de l'entrée et de la sortie des méthodes de service. */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void avantService(JoinPoint joinPoint) {
        log.info("[@Before] {} paramètres={}",
                joinPoint.getSignature().toShortString(), Arrays.toString(joinPoint.getArgs()));
    }

    @After("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void apresService(JoinPoint joinPoint) {
        log.info("[@After] {} terminée", joinPoint.getSignature().toShortString());
    }
}
