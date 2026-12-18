# Activité Spring AOP

## Les pointcuts

| Pointcut | Méthodes interceptées |
|---|---|
| `execution(* tn.esprit.spring.service.*.*(..))` | toutes les méthodes de toutes les classes du package `service` (sans ses sous-packages), quels que soient le type de retour et les paramètres |
| `execution(public * *(..))` | toutes les méthodes publiques de tous les beans Spring |
| `execution(* set*(..))` | toutes les méthodes dont le nom commence par `set` |
| `execution(* tn.spring.esponline.productservice.*.*(..))` | toutes les méthodes des classes du package `productservice` |

## Questions

**Qu'est-ce que l'AOP et quels sont ses avantages ?**
La programmation orientée aspect isole les préoccupations transversales (journalisation,
performance, exceptions, sécurité, transactions) dans des aspects. Le code métier reste lisible,
la règle n'est écrite qu'une fois et on peut l'activer ou la retirer sans modifier les services.

**Différence entre @Before, @After et @Around ?**
`@Before` s'exécute avant la méthode. `@After` s'exécute après elle, qu'elle réussisse ou échoue.
`@Around` l'entoure : il décide d'appeler ou non la méthode, peut modifier les arguments, le
résultat ou l'exception. `@AfterReturning` et `@AfterThrowing` ne réagissent respectivement qu'à
un succès ou qu'à une exception.

**Rôle de ProceedingJoinPoint ?**
Il n'est utilisé que par `@Around`. Il donne accès à la signature et aux arguments, et sa méthode
`proceed()` exécute la méthode interceptée. Sans cet appel, la méthode métier ne s'exécute pas, et
sa valeur doit être retournée à l'appelant.

**Quelles autres préoccupations transversales traiter avec l'AOP ?**
La sécurité (contrôle des rôles), les transactions (`@Transactional`), le cache, la reprise sur
erreur, la limitation de débit, l'audit des modifications et la collecte de métriques.
