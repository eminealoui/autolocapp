package tn.esprit.autoloc.aspect;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

// Atelier 9 : active la programmation orientee aspect (AOP) dans l'application.
// proxyTargetClass = true : Spring cree les proxies par heritage de la classe (CGLIB),
// donc les aspects s'appliquent aux classes *ServiceImpl meme injectees via leur interface.
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AopConfig {
}
