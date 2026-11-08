# AutoLoc

<p align="center">
  <img src="https://skillicons.dev/icons?i=java,spring,hibernate,maven,mysql,git,github,idea,postman" alt="Java, Spring, Hibernate, Maven, MySQL, Git, GitHub, IntelliJ IDEA, Postman" />
</p>

Plateforme de gestion de location de véhicules **multi-agences** : étude de cas du module
UP ASI (Architecture des Systèmes d'Information), ESPRIT.

> **Statut : Atelier 5** : entités JPA, couches Repository et Service, API REST (Spring MVC) testée avec Postman et documentée avec SpringDoc / Swagger UI.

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

- **DTO** (`web/dto`) : un `…Request` (entrée, avec les contraintes) et un `…Response` (sortie) par entité, en `record`. Les associations passent par des identifiants (`agenceId`, `vehiculeId`, `equipementIds`…), les entités JPA ne sortent plus de l'API. Un contrat accepte une liste `paiements` à la création.
- **Mappers** (`mapper`) : un `@Component` par entité (`toResponse`, `toEntity`, `updateEntity`).
- **Services** : prennent un `…Request` et renvoient un `…Response`; les associations sont résolues par identifiant (404 si absent).
- **Validation** : `spring-boot-starter-validation`, annotations Bean Validation (`@NotBlank`, `@Size`, `@Email`, `@Pattern`, `@PositiveOrZero`, `@PastOrPresent`, `@Valid`…) sur les DTO, `@Valid` dans les contrôleurs.
- **Erreurs** : `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) renvoie un `ErrorResponse` (`statut`, `erreur`, `message`, `champs`, `chemin`, `horodatage`) : 400 (validation, JSON illisible, paramètre incorrect), 404, 409 (unicité ou référence) et 500.
