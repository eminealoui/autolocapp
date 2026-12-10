package tn.esprit.autoloc.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

// Atelier 9 : pointcuts reutilisables par les aspects.
@Aspect
public class ServicePointcuts {

    // Toutes les methodes publiques des classes *ServiceImpl du package service
    @Pointcut("execution(public * tn.esprit.autoloc.service.*ServiceImpl.*(..))")
    public void toutesLesMethodesDeService() {
    }

    // Uniquement les methodes de consultation (find*, get*) -> utile pour les logs ciblees
    @Pointcut("execution(public * tn.esprit.autoloc.service.*ServiceImpl.find*(..)) "
            + "|| execution(public * tn.esprit.autoloc.service.*ServiceImpl.get*(..))")
    public void methodesDeConsultation() {
    }
}
