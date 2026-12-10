# Atelier 9 — Programmation orientée aspect (AOP)

Package `tn.esprit.autoloc.aspect`. Dépendance ajoutée au `pom.xml` : `spring-boot-starter-aop` (AspectJ).

| Classe | Rôle |
|---|---|
| `AopConfig` | `@Configuration` + `@EnableAspectJAutoProxy(proxyTargetClass = true)` : active l'AOP |
| `ServicePointcuts` | pointcuts réutilisables (`execution(public * tn.esprit.autoloc.service.*ServiceImpl.*(..))`) |
| `LoggingAspect` | `@Before`, `@AfterReturning`, `@AfterThrowing`, `@After` : journalisation des appels de service |
| `PerformanceAspect` | `@Around` : mesure du temps d'exécution (WARN au-delà de 500 ms) |

Les DTO portent `@ToString` afin que les arguments et résultats soient lisibles dans les logs.

## Advices

| Advice | Moment | Ce qui est journalisé |
|---|---|---|
| `@Before` | avant la méthode | classe, méthode, arguments |
| `@Around` | autour de la méthode (`proceed()`) | durée d'exécution (même en cas d'exception, grâce à `finally`) |
| `@AfterReturning` | après un retour normal | résultat (taille pour une liste, `toString` sinon) |
| `@AfterThrowing` | après une exception | type et message de l'exception (elle est ensuite propagée) |
| `@After` | toujours (équivalent `finally`) | fin de la méthode |

## Exemple de logs

Appel `GET /api/clients/top-reservations` :

```
[AOP @Before] --> ClientServiceImpl.findTop5ClientsParNombreReservations() arguments = []
[AOP @AfterReturning] <-- findTop5ClientsParNombreReservations() retourne 3 element(s)
[AOP @After] == fin de ClientServiceImpl.findTop5ClientsParNombreReservations()
[AOP @Around] ClientServiceImpl.findTop5ClientsParNombreReservations() execute en 12 ms
```

Appel en erreur (`GET /api/clients/999999`) : `@Before`, puis `[AOP @AfterThrowing] !! findById() a leve
ResourceNotFoundException : Client introuvable avec l'identifiant 999999`, puis `@After` et `@Around`.

## Remarques

- Un aspect ne s'applique qu'aux appels qui passent par le proxy Spring (controller → service). Un appel d'une méthode
  à une autre dans la même classe n'est pas intercepté (*self-invocation*).
- Ordre d'exécution (`@Order(1)` sur `PerformanceAspect`, `@Order(2)` sur `LoggingAspect`) : `@Around` (début) →
  `@Before` → méthode → `@AfterReturning` ou `@AfterThrowing` → `@After` → `@Around` (fin). Le log `@Around`
  s'affiche donc en dernier.
- Le niveau de log `tn.esprit.autoloc=INFO` (`application.properties`) suffit pour voir toutes les traces.
