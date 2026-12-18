package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/** Atelier 10, TP 02 : temps d'exécution des méthodes de service. */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    static final long SEUIL_MS = 1000;

    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            // le finally mesure aussi les appels qui échouent
            long duree = (System.nanoTime() - debut) / 1_000_000;
            String methode = joinPoint.getSignature().toShortString();
            if (duree > SEUIL_MS) {
                log.warn("[@Around] {} LENTE : {} ms (seuil {} ms)", methode, duree, SEUIL_MS);
            } else {
                log.info("[@Around] {} exécutée en {} ms", methode, duree);
            }
        }
    }
}
