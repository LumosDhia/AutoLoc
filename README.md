# AutoLoc

<p align="center">
  <img src="https://skillicons.dev/icons?i=java,spring,hibernate,maven,mysql,git,github,idea,postman" alt="Java, Spring, Hibernate, Maven, MySQL, Git, GitHub, IntelliJ IDEA, Postman" />
</p>

Plateforme de gestion de location de véhicules **multi-agences** : étude de cas du module
UP ASI (Architecture des Systèmes d'Information), ESPRIT.

> **Statut : Atelier 6** : entités JPA, couches Repository et Service, API REST (Spring MVC) testée avec Postman et documentée avec SpringDoc / Swagger UI, DTO, validation et gestion centralisée des erreurs.

## 1. Objectifs du projet

- Permettre à des **clients** de consulter le parc de véhicules disponibles et de réserver en ligne.
- Permettre aux **agences** de gérer leur parc (véhicules, disponibilité, maintenance) et leurs locations.
- Offrir aux **responsables d'agence** un suivi de l'activité de leur agence.
- Offrir aux **administrateurs** une vue globale et la gestion des agences et des utilisateurs.
- Exposer le tout via une **API REST** documentée (Swagger / springdoc-openapi).

## 2. Acteurs identifiés

| Acteur | Rôle |
|---|---|
| **Client** | Recherche un véhicule, réserve, consulte et annule ses réservations. |
| **Agent d'agence** | Gère le parc de son agence, enregistre départs/retours, crée des locations au comptoir. |
| **Responsable d'agence (Manager)** | Supervise son agence : statistiques, tarifs, validation des opérations sensibles. |
| **Administrateur** | Gère les agences, les comptes utilisateurs, les rôles et la configuration globale. |

## 3. Cas d'utilisation (première liste)

**Client**
- S'inscrire / se connecter
- Rechercher des véhicules disponibles (agence, dates, catégorie)
- Réserver un véhicule
- Consulter / annuler ses réservations

**Agent d'agence**
- Gérer les véhicules de l'agence (ajout, modification, retrait)
- Enregistrer la remise et le retour d'un véhicule
- Créer une location au comptoir
- Déclarer une maintenance ou un sinistre

**Responsable d'agence (Manager)**
- Consulter les statistiques de l'agence (taux d'occupation, chiffre d'affaires)
- Définir et modifier les tarifs
- Gérer les agents de son agence

**Administrateur**
- Créer et configurer les agences
- Gérer les utilisateurs et leurs rôles
- Superviser l'activité globale de la plateforme

## 4. Environnement fonctionnel

### Terminal : Java, MySQL, Git

![Terminal : versions de Java et MySQL, nom et email Git](docs/terminal.png)

### Base de données : MariaDB au lieu de MySQL

Le poste de développement tourne sous Debian 13, où le SGBD fourni par défaut est **MariaDB**
(le paquet `mysql` installe MariaDB). Le pilote MySQL (`mysql-connector-j`) n'arrive pas à s'y
connecter : l'application s'arrête au démarrage (`Unable to determine Dialect without JDBC metadata`).
Le projet utilise donc le pilote MariaDB.

Cela ne change rien au projet :

- MariaDB est un fork de MySQL : même langage SQL, même port (3306), mêmes types de colonnes.
- Seules deux lignes diffèrent : la dépendance `mariadb-java-client` dans `pom.xml` et le préfixe
  `jdbc:mariadb://` dans `application.properties`.
- Les entités, les annotations JPA et la configuration Hibernate restent identiques : Hibernate
  détecte le dialecte tout seul et génère les mêmes tables.

Pour revenir à MySQL, il suffit de remettre `mysql-connector-j` et `jdbc:mysql://`.

### IntelliJ IDEA Ultimate

![IntelliJ IDEA Ultimate avec le projet AutoLoc](docs/intellij.png)

### Postman : collection AutoLoc-API

![Postman avec la collection AutoLoc-API](docs/postman.png)

## 5. Couches Repository et Service (Ateliers 3 et 4)

### Repositories

Le package `tn.esprit.autoloc.repository` contient une interface par entité, nommée avec le
préfixe `I`. Toutes étendent `JpaRepository<Entité, Long>` : CRUD complet, `findAll` renvoie une
`List`, tri, pagination et `flush` disponibles. Aucune implémentation n'est écrite : Spring Data
génère le proxy au démarrage.

| Entité | Repository | Service |
|---|---|---|
| Agence | `IAgenceRepository` | `IAgenceService` / `AgenceServiceImpl` |
| Employe | `IEmployeRepository` | `IEmployeService` / `EmployeServiceImpl` |
| Vehicule | `IVehiculeRepository` | `IVehiculeService` / `VehiculeServiceImpl` |
| Equipement | `IEquipementRepository` | `IEquipementService` / `EquipementServiceImpl` |
| Client | `IClientRepository` | `IClientService` / `ClientServiceImpl` |
| Reservation | `IReservationRepository` | `IReservationService` / `ReservationServiceImpl` |
| Contrat | `IContratRepository` | `IContratService` / `ContratServiceImpl` |
| Paiement | `IPaiementRepository` | `IPaiementService` / `PaiementServiceImpl` |
| Maintenance | `IMaintenanceRepository` | `IMaintenanceService` / `MaintenanceServiceImpl` |

### Services (Atelier 4)

Le package `tn.esprit.autoloc.service` contient, pour chaque entité, une interface `I…Service`
et sa classe `…ServiceImpl` annotée `@Service`. Le repository est injecté par constructeur
(`@RequiredArgsConstructor`, champ `final`, typé par l'interface) : aucun `new`, aucune
injection par attribut, aucun état modifiable.

Huit services exposent le même contrat CRUD ; `IPaiementService` est en lecture seule
(`findById`, `findAll`), les paiements suivant le cycle de vie de leur contrat.

| Méthode | Comportement |
|---|---|
| `create` | Refuse un identifiant non `null` (sinon `save` ferait un `merge`), applique la règle de gestion, puis `save`. |
| `findById` | `findById` puis `orElseThrow` : `ResourceNotFoundException` si l'id n'existe pas. |
| `findAll` | `findAll`, renvoie une `List`. |
| `update` | Charge l'existant, recopie les attributs modifiables (ni l'id ni les collections), puis `save`. |
| `deleteById` | Vérifie `existsById` (sinon `ResourceNotFoundException`) avant `deleteById`. |

Règles de gestion (`IllegalArgumentException`) :

| Service | Règle |
|---|---|
| Agence | Nom, ville et adresse obligatoires. |
| Employe | Nom, prénom et rôle obligatoires. |
| Vehicule | Tarif journalier non négatif. |
| Equipement | Libellé obligatoire. |
| Client | Nom, prénom et e-mail obligatoires. |
| Reservation | Date de fin non antérieure à la date de début. |
| Contrat | Montant total non négatif ; la suppression supprime les paiements par cascade. |
| Maintenance | Date de fin non antérieure à la date de début. |

L'exception métier `ResourceNotFoundException` se trouve dans `tn.esprit.autoloc.exception`.
Les réponses de l'atelier (modes d'injection, erreurs du conteneur, SonarQube, questions) sont
dans [docs/service-notes.md](docs/service-notes.md).

## 6. API REST, tests Postman et documentation Swagger (Atelier 5)

### Contrôleurs REST

Le package `tn.esprit.autoloc.web.controller` expose la couche Service en API REST. Le préfixe
commun `/api` est défini une seule fois (`server.servlet.context-path=/api`). Chaque contrôleur est
annoté `@RestController` et `@RequestMapping("/<ressource>")`, et dépend de l'interface
`I…Service` injectée par constructeur (`@RequiredArgsConstructor`, champ `final`).

| Opération | Verbe et route | Succès | Erreurs |
|---|---|---|---|
| Lister | `GET /api/<ressource>` | 200 | — |
| Consulter | `GET /api/<ressource>/{id}` | 200 | 404 |
| Créer | `POST /api/<ressource>` | 201 | 400 |
| Modifier | `PUT /api/<ressource>/{id}` | 200 | 404, 400 |
| Supprimer | `DELETE /api/<ressource>/{id}` | 204 | 404 |

Ressources : `agences`, `employes`, `vehicules`, `equipements`, `clients`, `reservations`,
`contrats`, `maintenances` (CRUD complet) et `paiements` (lecture seule : un `POST` renvoie 405).
`GlobalExceptionHandler` traduit `ResourceNotFoundException` en 404 et `IllegalArgumentException`
en 400, avec un corps JSON `statut`, `message`, `horodatage`.

Les boucles de sérialisation sont évitées par la paire `@JsonManagedReference` /
`@JsonBackReference` sur Contrat ↔ Paiement (composition, `cascade = ALL`) et par `@JsonIgnore` sur
les côtés inverses des autres associations.

### Postman

La collection **AutoLoc** (un dossier par entité, environnement **local** avec `baseUrl`) contient
84 requêtes : requêtes nominales, cas 404, cas 400 et scénario de cascade Contrat → Paiements.
Exportée dans [docs/postman/](docs/postman/).

Exemple : création d'un contrat avec ses paiements (201, cascade PERSIST).

![Postman : créer un contrat avec ses paiements](docs/postman/screenshots/07-creer-contrat-avec-paiements-201.png)

Exécution de toute la collection : 118 tests, 118 réussis, 0 échec.

![Postman : Run AutoLoc](docs/postman/screenshots/19-run-collection.png)

### Swagger UI

SpringDoc (`springdoc-openapi-starter-webmvc-ui`) génère la description OpenAPI à partir des
contrôleurs, enrichie par `OpenApiConfig` et les annotations `@Tag`, `@Operation`,
`@ApiResponse` et `@Parameter` :

- Swagger UI : http://localhost:8080/api/swagger-ui.html
- Description OpenAPI (JSON) : http://localhost:8080/api/v3/api-docs

![Swagger UI : AutoLoc API](docs/postman/screenshots/20-swagger-ui.png)

Toutes les captures, le tableau des endpoints, les annotations Jackson et les réponses de
l'atelier sont dans [docs/api-notes.md](docs/api-notes.md).

## 7. DTO, validation et gestion centralisée des erreurs (Atelier 6)

Captures : [docs/atelier6/](docs/atelier6/).

### 7.1 Utilisation des DTO

Avant, les contrôleurs recevaient et renvoyaient directement les entités JPA. Désormais, toutes les
réponses (et toutes les entrées) passent par des DTO.

- **DTO** (`web/dto`) : pour chaque entité, un `…Request` (entrée, avec ses contraintes) et un
  `…Response` (sortie), écrits en `record`. Les associations sont exprimées par des identifiants
  (`agenceId`, `vehiculeId`, `clientId`, `reservationId`, `equipementIds`) : les entités JPA ne sortent plus
  de l'API. Un contrat peut recevoir une liste `paiements` à la création et les renvoie dans sa réponse.
- **Mappers** (`mapper`) : un `@Component` par entité avec `toResponse`, `toEntity` et `updateEntity`
  (copie des champs simples).
- **Services** : prennent un `…Request` et renvoient un `…Response`. Les associations sont résolues par
  identifiant dans le service ; un identifiant inconnu donne un 404.
- **Contrôleurs** : signatures en `…Request` / `…Response`, `@Valid` sur chaque `@RequestBody`.

![DTO d'entrée ClientRequest](docs/atelier6/01-DTO-entree-ClientRequest.png)
![Mapper ClientMapper](docs/atelier6/04-Mapper-ClientMapper.png)
![Service ClientServiceImpl](docs/atelier6/06-Service-ClientServiceImpl.png)
![Contrôleur ClientController](docs/atelier6/08-Controleur-ClientController-1.png)

Exécution : création d'un client, puis lecture d'un contrat avec ses paiements, en DTO.

![Création et lecture d'un client](docs/atelier6/10-Execution-client-DTO.png)
![Véhicule et contrat avec ses paiements](docs/atelier6/11-Execution-vehicule-contrat-paiements.png)

### 7.2 Validation et gestion centralisée des erreurs

- **Dépendance** : `spring-boot-starter-validation` dans le `pom.xml`.
- **Contrôles de saisie** sur les DTO d'entrée (Bean Validation) : `@NotBlank`, `@NotNull`, `@Size`,
  `@Email`, `@Pattern` (téléphone), `@PositiveOrZero` / `@Positive`, `@Digits`, `@PastOrPresent`, `@Valid`
  pour les paiements imbriqués d'un contrat. La cohérence des dates (fin avant début) reste vérifiée
  dans le service.
- **`exception/GlobalExceptionHandler`** (`@RestControllerAdvice`) : une seule classe pour tous les
  contrôleurs, qui renvoie un `ErrorResponse` (`statut`, `erreur`, `message`, `champs`, `chemin`,
  `horodatage`).

| Cas | Statut |
|---|---|
| Données invalides (`@Valid`), détail champ par champ dans `champs` | 400 |
| JSON illisible, date ou valeur d'énumération incorrecte, paramètre de type incorrect | 400 |
| Règle métier (`IllegalArgumentException`, dates incohérentes) | 400 |
| Ressource ou association introuvable (`ResourceNotFoundException`) | 404 |
| Route inexistante | 404 |
| Méthode non autorisée (ex. `POST /paiements`) | 405 |
| Type de contenu non JSON | 415 |
| Doublon (e-mail, immatriculation…) ou ressource encore référencée | 409 |
| Erreur inattendue (journalisée, message générique) | 500 |

![Dépendance de validation](docs/atelier6/12-Validation-dependance-pom.png)
![Contrôles sur VehiculeRequest](docs/atelier6/13-Validation-VehiculeRequest.png)
![GlobalExceptionHandler](docs/atelier6/16-Erreurs-GlobalExceptionHandler-1.png)
![Client invalide : 400 avec les erreurs par champ](docs/atelier6/18-Test-client-invalide-400.png)
![404, 400 et 409](docs/atelier6/20-Test-404-400-409.png)
![405, 404 et 415](docs/atelier6/21-Test-405-404-415.png)

### 7.3 Vérifications

- Collection Postman mise à jour pour les DTO (associations par identifiant) : 84 requêtes, 118
  assertions, 0 échec, exécutée avec Newman contre la base Docker `autoloc-mysql`.
- `mvn test` : le contexte Spring démarre avec les nouveaux DTO, mappers, services et gestionnaire
  d'erreurs (1 test, 0 échec).

![Newman : 84 requêtes, 118 assertions, 0 échec](docs/atelier6/22-Newman-collection-84-requetes.png)
![mvn test](docs/atelier6/23-mvn-test.png)

Note : le conteneur `autoloc-mysql` est un MySQL 8 : avec le pilote MariaDB, ajouter
`allowPublicKeyRetrieval=true` à l'URL JDBC (usage local uniquement).
