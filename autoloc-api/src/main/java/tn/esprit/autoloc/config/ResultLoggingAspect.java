package tn.esprit.autoloc.config;

import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/** Homework Spring AOP : @AfterReturning avec un pointcut nommé et réutilisable. */
@Slf4j
@Aspect
@Component
public class ResultLoggingAspect {

    /** Les méthodes de lecture de la couche service. */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.find*(..))")
    public void lectures() {
        // point de coupe : le corps reste vide
    }

    @AfterReturning(pointcut = "lectures()", returning = "resultat")
    public void apresLecture(JoinPoint joinPoint, Object resultat) {
        // on journalise la taille d'une liste plutôt que tout son contenu
        Object resume = resultat instanceof Collection<?> liste ? liste.size() + " élément(s)" : resultat;
        log.info("[@AfterReturning] {} a retourné {}", joinPoint.getSignature().toShortString(), resume);
    }
}
