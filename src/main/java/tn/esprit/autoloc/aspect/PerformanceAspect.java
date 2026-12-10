package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Atelier 9 : mesure du temps d'execution des methodes de service avec @Around.
// @Around entoure l'appel : il decide quand (et si) la methode est executee via proceed().
// @Order(1) : aspect le plus externe, il entoure aussi les advices de LoggingAspect
@Slf4j
@Aspect
@Component
@Order(1)
public class PerformanceAspect {

    // Au-dela de ce seuil (en millisecondes), l'appel est signale comme lent
    private static final long SEUIL_MS = 500;

    @Around("tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDeService()")
    public Object mesurer(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
        long debut = System.nanoTime();
        try {
            return pjp.proceed(); // execute la vraie methode de service
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            if (dureeMs > SEUIL_MS) {
                log.warn("[AOP @Around] {}() lente : {} ms (seuil {} ms)", methode, dureeMs, SEUIL_MS);
            } else {
                log.info("[AOP @Around] {}() execute en {} ms", methode, dureeMs);
            }
        }
    }
}
