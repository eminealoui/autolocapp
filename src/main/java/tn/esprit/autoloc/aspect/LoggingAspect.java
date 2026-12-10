package tn.esprit.autoloc.aspect;

import java.util.Arrays;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Atelier 9 : journalisation des appels aux methodes de la couche service.
// Advices utilises : @Before, @AfterReturning, @AfterThrowing, @After.
@Slf4j
@Aspect
@Component
@Order(2)
public class LoggingAspect {

    private static final String SERVICES = "tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDeService()";

    // Avant l'execution : nom de la methode et arguments recus
    @Before(SERVICES)
    public void avant(JoinPoint jp) {
        log.info("[AOP @Before] --> {}.{}() arguments = {}",
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName(),
                Arrays.toString(jp.getArgs()));
    }

    // Apres une execution reussie : resultat (resume si c'est une collection)
    @AfterReturning(pointcut = SERVICES, returning = "resultat")
    public void apresSucces(JoinPoint jp, Object resultat) {
        log.info("[AOP @AfterReturning] <-- {}() retourne {}", jp.getSignature().getName(), resume(resultat));
    }

    // Apres une exception : type et message de l'erreur
    @AfterThrowing(pointcut = SERVICES, throwing = "ex")
    public void apresException(JoinPoint jp, Throwable ex) {
        log.warn("[AOP @AfterThrowing] !! {}() a leve {} : {}",
                jp.getSignature().getName(), ex.getClass().getSimpleName(), ex.getMessage());
    }

    // Apres l'execution, avec succes ou non (equivalent d'un finally)
    @After(SERVICES)
    public void apres(JoinPoint jp) {
        log.info("[AOP @After] == fin de {}.{}()",
                jp.getSignature().getDeclaringType().getSimpleName(), jp.getSignature().getName());
    }

    private String resume(Object resultat) {
        if (resultat == null) {
            return "null / void";
        }
        if (resultat instanceof Collection<?> c) {
            return c.size() + " element(s)";
        }
        return resultat.toString();
    }
}
