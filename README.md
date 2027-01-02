# AutoLoc

<p align="center">
  <img src="docs/media/logo.png" alt="AutoLoc" width="260" />
</p>

<p align="center">
  <b><a href="https://autoloc.lumosdhia.com">Live demo</a></b>: a multi-agency car rental platform with a Spring Boot REST API, where each visitor gets a private sandbox.
</p>

<p align="center">
  <a href="https://github.com/LumosDhia/AutoLoc/actions/workflows/tests.yml"><img src="https://github.com/LumosDhia/AutoLoc/actions/workflows/tests.yml/badge.svg" alt="Tests" /></a>
  <img src="https://img.shields.io/badge/MariaDB-003545?logo=mariadb&logoColor=white" alt="MariaDB" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT license" /></a>
</p>

<p align="center">
  <img src="https://skillicons.dev/icons?i=java,spring,hibernate,maven,git,github,idea,postman" alt="Java, Spring, Hibernate, Maven, Git, GitHub, IntelliJ IDEA, Postman" />
</p>

Plateforme de gestion de location de véhicules **multi-agences** : étude de cas du module
UP ASI (Architecture des Systèmes d'Information), ESPRIT.

> **Statut : Atelier 10** : entités JPA et associations, couches Repository et Service, API REST (Spring MVC)
> documentée avec SpringDoc / Swagger UI, DTO, validation, gestion centralisée des erreurs et services
> d'affectation entre entités, tâches planifiées et aspects Spring AOP.

[![Vue d'ensemble de la démo](docs/media/overview.png)](https://autoloc.lumosdhia.com)

## Sommaire

1. [Objectifs du projet](#objectifs)
2. [Acteurs identifiés](#acteurs)
3. [Cas d'utilisation](#cas-utilisation)
4. [Lancer le projet](#lancer)
5. [Environnement de développement (Atelier 0)](#atelier-0)
6. [Modèle de données (Ateliers 1 et 2)](#ateliers-1-2)
7. [Couches Repository et Service (Ateliers 3 et 4)](#ateliers-3-4)
   - [Repositories](#repositories)
   - [Services](#services)
8. [API REST, Postman et Swagger (Atelier 5)](#atelier-5)
   - [Contrôleurs REST](#controleurs)
   - [Postman](#postman)
   - [Swagger UI](#swagger)
9. [DTO, validation et gestion des erreurs (Atelier 6)](#atelier-6)
   - [Utilisation des DTO](#dto)
   - [Validation et gestion centralisée des erreurs](#validation)
   - [Vérifications](#verifications-6)
10. [Affectations avec Spring Data JPA (Atelier 7)](#atelier-7)
    - [Les cinq services](#services-affectation)
    - [Endpoints](#endpoints-affectation)
    - [Choix de conception](#choix-affectation)
    - [Vérifications](#verifications-7)
11. [Tâches planifiées avec @Scheduled (Atelier 8)](#atelier-8)
    - [Les deux services planifiés](#services-planifies)
    - [Expressions cron](#cron)
    - [Choix de conception](#choix-scheduler)
    - [Vérifications](#verifications-8)
12. [Keyword et JPQL (Atelier 9)](#atelier-9)
13. [Spring AOP (Atelier 10)](#atelier-10)

## Interface web et démo

L'application sert une interface web sur `/api/` pour lister, ajouter, modifier et supprimer.

Démo publique : <https://autoloc.lumosdhia.com>. Avec le profil `demo`, chaque visiteur reçoit sa propre
base H2 en mémoire avec des données d'exemple. Ses changements ne sont visibles que par lui. La base est
supprimée 10 minutes après la fermeture de la page, et au plus tard après 1 heure.

![Liste des véhicules](docs/media/vehicles.png)

```bash
cd autoloc-api
docker build -t autoloc-demo . && docker run --rm -p 8097:8080 autoloc-demo   # http://localhost:8097/api/
```

<a id="objectifs"></a>

## 1. Objectifs du projet

- Permettre à des **clients** de consulter le parc de véhicules disponibles et de réserver en ligne.
- Permettre aux **agences** de gérer leur parc (véhicules, disponibilité, maintenance) et leurs locations.
- Offrir aux **responsables d'agence** un suivi de l'activité de leur agence.
- Offrir aux **administrateurs** une vue globale et la gestion des agences et des utilisateurs.
- Exposer le tout via une **API REST** documentée (Swagger / springdoc-openapi).

[↑ Sommaire](#sommaire)

<a id="acteurs"></a>

## 2. Acteurs identifiés

| Acteur | Rôle |
|---|---|
| **Client** | Recherche un véhicule, réserve, consulte et annule ses réservations. |
| **Agent d'agence** | Gère le parc de son agence, enregistre départs/retours, crée des locations au comptoir. |
| **Responsable d'agence (Manager)** | Supervise son agence : statistiques, tarifs, validation des opérations sensibles. |
| **Administrateur** | Gère les agences, les comptes utilisateurs, les rôles et la configuration globale. |

[↑ Sommaire](#sommaire)

<a id="cas-utilisation"></a>

## 3. Cas d'utilisation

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

[↑ Sommaire](#sommaire)

<a id="lancer"></a>

## 4. Lancer le projet

Prérequis : JDK 17, Maven et une base MySQL ou MariaDB.

```bash
cd autoloc-api
mvn clean verify          # compile, lance les tests et construit le jar
mvn spring-boot:run       # démarre l'API sur http://localhost:8080/api
```

Par défaut, `application.properties` se connecte à `jdbc:mariadb://localhost:3306/autoloc_db` avec
l'utilisateur `root` et le mot de passe de la variable `DB_PASSWORD`.

Pour utiliser la base Docker `autoloc-mysql` (MySQL 8, port 3307), créer un fichier local
`autoloc-api/config/application.properties` (non versionné), que Spring Boot charge automatiquement
au-dessus de la configuration du projet :

```properties
spring.datasource.url=jdbc:mariadb://localhost:3307/autoloc_db?allowPublicKeyRetrieval=true
spring.datasource.password=<mot de passe root du conteneur>
```

`allowPublicKeyRetrieval=true` est nécessaire pour se connecter à MySQL 8 avec le pilote MariaDB
(usage local uniquement).

| Lien | Adresse |
|---|---|
| Swagger UI | http://localhost:8080/api/swagger-ui.html |
| Description OpenAPI (JSON) | http://localhost:8080/api/v3/api-docs |
| Collection Postman | [docs/postman/](docs/postman/) |

Lancer toute la collection avec Newman :

```bash
npx newman run docs/postman/AutoLoc.postman_collection.json -e docs/postman/local.postman_environment.json
```

[↑ Sommaire](#sommaire)

<a id="atelier-0"></a>

## 5. Environnement de développement (Atelier 0)

Rendu : [docs/atelier0.pdf](docs/atelier0.pdf). Détails : [docs/environment.md](docs/environment.md).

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

[↑ Sommaire](#sommaire)

<a id="ateliers-1-2"></a>

## 6. Modèle de données (Ateliers 1 et 2)

Rendu : [docs/Atelier1-2-screenshots.pdf](docs/Atelier1-2-screenshots.pdf).

Le package `tn.esprit.autoloc.domain` contient neuf entités JPA (Lombok pour les accesseurs et les
constructeurs) et cinq énumérations : `CategorieVehicule`, `StatutVehicule`, `StatutReservation`,
`RoleEmploye` et `ModePaiement`.

| Association | Type | Côté propriétaire (clé étrangère) |
|---|---|---|
| Agence → Vehicule | `@OneToMany` / `@ManyToOne` | Vehicule (`id_agence`) |
| Agence → Employe | `@OneToMany` / `@ManyToOne` | Employe (`id_agence`) |
| Vehicule ↔ Equipement | `@ManyToMany` | Vehicule (table `vehicule_equipement`) |
| Client → Reservation | `@OneToMany` / `@ManyToOne` | Reservation (`id_client`) |
| Vehicule → Reservation | `@OneToMany` / `@ManyToOne` | Reservation (`id_vehicule`) |
| Reservation ↔ Contrat | `@OneToOne` | Contrat (`id_reservation`, unique) |
| Contrat → Paiement | `@OneToMany`, `cascade = ALL`, `orphanRemoval` | Paiement (`id_contrat`) |
| Maintenance → Vehicule | `@ManyToOne` unidirectionnelle | Maintenance (`id_vehicule`) |

[↑ Sommaire](#sommaire)

<a id="ateliers-3-4"></a>

## 7. Couches Repository et Service (Ateliers 3 et 4)

<a id="repositories"></a>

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

<a id="services"></a>

### Services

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

[↑ Sommaire](#sommaire)

<a id="atelier-5"></a>

## 8. API REST, Postman et Swagger (Atelier 5)

<a id="controleurs"></a>

### Contrôleurs REST

Le package `tn.esprit.autoloc.web.controller` expose la couche Service en API REST. Le préfixe
commun `/api` est défini une seule fois (`server.servlet.context-path=/api`). Chaque contrôleur est
annoté `@RestController` et `@RequestMapping("/<ressource>")`, et dépend de l'interface
`I…Service` injectée par constructeur (`@RequiredArgsConstructor`, champ `final`).

| Opération | Verbe et route | Succès | Erreurs |
|---|---|---|---|
| Lister | `GET /api/<ressource>` | 200 | - |
| Consulter | `GET /api/<ressource>/{id}` | 200 | 404 |
| Créer | `POST /api/<ressource>` | 201 | 400 |
| Modifier | `PUT /api/<ressource>/{id}` | 200 | 404, 400 |
| Supprimer | `DELETE /api/<ressource>/{id}` | 204 | 404 |

Ressources : `agences`, `employes`, `vehicules`, `equipements`, `clients`, `reservations`,
`contrats`, `maintenances` (CRUD complet) et `paiements` (lecture seule : un `POST` renvoie 405).
`GlobalExceptionHandler` traduit `ResourceNotFoundException` en 404 et `IllegalArgumentException`
en 400, avec un corps JSON `statut`, `message`, `horodatage` (complété à l'[Atelier 6](#validation)).

Les boucles de sérialisation sont évitées par la paire `@JsonManagedReference` /
`@JsonBackReference` sur Contrat ↔ Paiement (composition, `cascade = ALL`) et par `@JsonIgnore` sur
les côtés inverses des autres associations.

<a id="postman"></a>

### Postman

La collection **AutoLoc** (un dossier par entité, environnement **local** avec `baseUrl`) contenait
84 requêtes à cet atelier : requêtes nominales, cas 404, cas 400 et scénario de cascade
Contrat → Paiements. Exportée dans [docs/postman/](docs/postman/).

Exemple : création d'un contrat avec ses paiements (201, cascade PERSIST).

![Postman : créer un contrat avec ses paiements](docs/postman/screenshots/07-creer-contrat-avec-paiements-201.png)

Exécution de toute la collection : 118 tests, 118 réussis, 0 échec.

![Postman : Run AutoLoc](docs/postman/screenshots/19-run-collection.png)

<a id="swagger"></a>

### Swagger UI

SpringDoc (`springdoc-openapi-starter-webmvc-ui`) génère la description OpenAPI à partir des
contrôleurs, enrichie par `OpenApiConfig` et les annotations `@Tag`, `@Operation`,
`@ApiResponse` et `@Parameter` (adresses dans [Lancer le projet](#lancer)).

![Swagger UI : AutoLoc API](docs/postman/screenshots/20-swagger-ui.png)

Toutes les captures, le tableau des endpoints, les annotations Jackson et les réponses de
l'atelier sont dans [docs/api-notes.md](docs/api-notes.md).

[↑ Sommaire](#sommaire)

<a id="atelier-6"></a>

## 9. DTO, validation et gestion des erreurs (Atelier 6)

Captures : [docs/atelier6/](docs/atelier6/).

<a id="dto"></a>

### Utilisation des DTO

Avant, les contrôleurs recevaient et renvoyaient directement les entités JPA. Désormais, toutes les
réponses (et toutes les entrées) passent par des DTO.

- **DTO** (`web/dto`) : pour chaque entité, un `…Request` (entrée, avec ses contraintes) et un
  `…Response` (sortie), écrits en `record`. Les associations sont exprimées par des identifiants
  (`agenceId`, `vehiculeId`, `clientId`, `reservationId`, `equipementIds`) : les entités JPA ne sortent plus
  de l'API. Un contrat peut recevoir une liste `paiements` à la création et les renvoie dans sa réponse.
  Trois DTO de sortie ont ensuite été renommés à l'[Atelier 7](#choix-affectation).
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

<a id="validation"></a>

### Validation et gestion centralisée des erreurs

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
| Paramètre de requête obligatoire absent (ajouté à l'Atelier 7) | 400 |
| Règle métier (`IllegalArgumentException`, dates incohérentes) | 400 |
| Ressource ou association introuvable (`ResourceNotFoundException`) | 404 |
| Route inexistante | 404 |
| Méthode non autorisée (ex. `POST /paiements`) | 405 |
| Type de contenu non JSON | 415 |
| Doublon (e-mail, immatriculation…) ou ressource encore référencée | 409 |
| Affectation impossible (`IllegalStateException`, ajouté à l'Atelier 7) | 409 |
| Erreur inattendue (journalisée, message générique) | 500 |

![Dépendance de validation](docs/atelier6/12-Validation-dependance-pom.png)
![Contrôles sur VehiculeRequest](docs/atelier6/13-Validation-VehiculeRequest.png)
![GlobalExceptionHandler](docs/atelier6/16-Erreurs-GlobalExceptionHandler-1.png)
![Client invalide : 400 avec les erreurs par champ](docs/atelier6/18-Test-client-invalide-400.png)
![404, 400 et 409](docs/atelier6/20-Test-404-400-409.png)
![405, 404 et 415](docs/atelier6/21-Test-405-404-415.png)

<a id="verifications-6"></a>

### Vérifications

- Collection Postman mise à jour pour les DTO (associations par identifiant) : 84 requêtes, 118
  assertions, 0 échec, exécutée avec Newman contre la base Docker `autoloc-mysql`.
- `mvn test` : le contexte Spring démarre avec les nouveaux DTO, mappers, services et gestionnaire
  d'erreurs (1 test, 0 échec).

![Newman : 84 requêtes, 118 assertions, 0 échec](docs/atelier6/22-Newman-collection-84-requetes.png)
![mvn test](docs/atelier6/23-mvn-test.png)

[↑ Sommaire](#sommaire)

<a id="atelier-7"></a>

## 10. Affectations avec Spring Data JPA (Atelier 7)

Objectif : créer des liens entre entités déjà enregistrées (ou créées ensemble) en respectant le côté
propriétaire de chaque relation, dans une transaction (`@Transactional`). Les services renvoient des
DTO et les contrôleurs se limitent à exposer les services (aucune logique métier).

<a id="services-affectation"></a>

### Les cinq services

| Signature | Relation | Où se fait l'affectation |
|---|---|---|
| `ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom)` | Reservation → Client, `@ManyToOne` bidirectionnelle | Sur la réservation ; la liste `reservations` du client est aussi mise à jour |
| `VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement)` | Vehicule ↔ Equipement, `@ManyToMany` | Sur le véhicule (table de jointure) ; la liste `vehicules` de l'équipement est aussi mise à jour |
| `VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation)` | Maintenance → Vehicule, `@ManyToOne` unidirectionnelle | Sur la maintenance, seule entité qui porte la référence |
| `ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin)` | Contrat ↔ Reservation, `@OneToOne` | Sur le contrat (`id_reservation`) ; les deux côtés sont liés en mémoire |
| `ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO)` | Création des deux entités | La réservation est enregistrée, puis le contrat qui la référence, dans la même transaction |

Répartition : `IReservationService` (1 et 5), `IVehiculeService` (2 et 3), `IContratService` (4).
Les recherches utilisent des requêtes dérivées ajoutées aux repositories :
`findByNomIgnoreCaseAndPrenomIgnoreCase`, `findByImmatriculation`, `findFirstByDescription`,
`findFirstByDateSignatureAndReservationIsNull` et `findFirstByDateDebutAndDateFinAndContratIsNull`.

<a id="endpoints-affectation"></a>

### Endpoints

| Service | Verbe et route | Succès | Erreurs |
|---|---|---|---|
| `affecterReservationAClient` | `PUT /api/reservations/{idReservation}/affecter-client?nom=&prenom=` | 200 | 404, 409 (homonymes), 400 |
| `affecterVehiculeAEquipement` | `PUT /api/vehicules/{idVehicule}/equipements/{idEquipement}` | 200 | 404, 409 (déjà affecté) |
| `affecterMaintenanceAvehicule` | `PUT /api/vehicules/affecter-maintenance?description=&immatriculation=` | 200 | 404, 400 |
| `affecterContratAReservation` | `PUT /api/contrats/affecter-reservation?dateSignature=&dateDebut=&dateFin=` | 200 | 404, 400 |
| `creerReservationEtContratAssocie` | `POST /api/reservations/avec-contrat` | 201 | 400, 404 |

Exemple de corps pour `POST /api/reservations/avec-contrat` (les dates sont au format `AAAA-MM-JJ`) :

```json
{
  "dateDebut": "2026-12-10",
  "dateFin": "2026-12-13",
  "statut": "CONFIRMEE",
  "vehiculeId": 13,
  "clientId": 7,
  "dateSignature": "2026-12-09",
  "valide": true
}
```

<a id="choix-affectation"></a>

### Choix de conception

- **Noms des DTO** : pour respecter les signatures demandées, `ReservationResponse`, `VehiculeResponse`
  et `ContratResponse` ont été renommés `ReservationResponseDTO`, `VehiculeDTO` et `ContratDTO`.
  `ReservationWithContratRequestDTO` a été ajouté.
- **Recherche par valeur** : le client est retrouvé par nom et prénom (404 s'il n'existe pas, 409 si
  plusieurs clients portent le même nom). La maintenance est retrouvée par sa description et le
  véhicule par son immatriculation. Le contrat est retrouvé par sa date de signature parmi les
  contrats sans réservation, et la réservation par sa période parmi celles sans contrat.
- **Statut du véhicule** : si la maintenance affectée est en cours aujourd'hui, le véhicule passe au
  statut `MAINTENANCE`.
- **Montant du contrat** : dans `creerReservationEtContratAssocie`, si `montantTotal` est absent, il
  vaut tarif journalier × nombre de jours (au moins 1).
- **Réponses** : `ReservationResponseDTO` contient désormais `contratId`.

<a id="verifications-7"></a>

### Vérifications

- Nouveau dossier **Affectations (Atelier 7)** dans la collection Postman : 23 requêtes (données de
  départ, les cinq affectations, vérification par `GET` et cas d'erreur 400, 404 et 409).
- Collection complète exécutée avec Newman contre la base Docker `autoloc-mysql` : 107 requêtes,
  153 assertions, 0 échec (deux exécutions successives).
- `mvn clean verify` : 1 test, 0 échec, jar construit.

[↑ Sommaire](#sommaire)

<a id="atelier-8"></a>

## 11. Tâches planifiées avec @Scheduled (Atelier 8)

Objectif : exécuter automatiquement des traitements métier à heure fixe, sans appel HTTP. La
planification est activée par `@EnableScheduling` sur `AutolocApiApplication`, et les deux services
se trouvent dans le paquet `tn.esprit.autoloc.scheduler`.

<a id="services-planifies"></a>

### Les deux services planifiés

| Service | Méthode | Quand | Traitement |
|---|---|---|---|
| `ContratSchedulerService` | `verifierContratsArrivantAEcheance()` | Du lundi au vendredi à 7h | Identifie les contrats valides qui arrivent à échéance sous 48 heures et les signale dans les logs (contrat, réservation, date de fin, véhicule, client) |
| `VehiculeSchedulerService` | `cloturerLocationsTerminees()` | Tous les jours à 1h | Les réservations `CONFIRMEE` dont la date de fin est passée passent à `StatutReservation.TERMINEE`, et leur véhicule redevient `DISPONIBLE` |

Requêtes dérivées ajoutées aux repositories :

- `IContratRepository.findByValideTrueAndReservationDateFinBetween(LocalDate debut, LocalDate fin)`
- `IReservationRepository.findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date)`

<a id="cron"></a>

### Expressions cron

Une expression cron Spring compte six champs : seconde, minute, heure, jour du mois, mois, jour de la
semaine. Elles sont définies dans `application.properties`, avec le fuseau `Africa/Tunis` :

```properties
autoloc.scheduler.zone=Africa/Tunis
autoloc.scheduler.contrats-echeance.cron=0 0 7 * * MON-FRI
autoloc.scheduler.fin-location.cron=0 0 1 * * *
```

| Expression | Lecture |
|---|---|
| `0 0 7 * * MON-FRI` | À 7h00:00, chaque jour du lundi au vendredi |
| `0 0 1 * * *` | À 1h00:00, chaque jour |

<a id="choix-scheduler"></a>

### Choix de conception

- **Échéance d'un contrat** : l'entité `Contrat` n'a pas de date de fin propre ; son échéance est la
  date de fin de la réservation qu'il couvre. Sont retenus les contrats valides dont la réservation se
  termine aujourd'hui, demain ou après-demain.
- **Fin de location** : à 1h du matin, une réservation dont la date de fin est la veille ou plus
  ancienne est terminée. Seules les réservations `CONFIRMEE` sont clôturées (une réservation
  `ANNULEE` ou `EN_ATTENTE` n'a pas donné lieu à une location).
- **Statut du véhicule** : il ne repasse à `DISPONIBLE` que s'il était `LOUE` ; un véhicule parti en
  `MAINTENANCE` garde ce statut.
- **Transactions** : les méthodes planifiées sont `@Transactional`, donc les changements de statut
  sont enregistrés par Hibernate sans appel explicite à `save`.
- **Testabilité** : chaque méthode planifiée appelle une méthode qui reçoit la date du jour en
  paramètre (`identifierContratsArrivantAEcheance(LocalDate)`, `cloturerLocationsTerminees(LocalDate)`),
  ce qui permet de la tester avec une date fixe. Les expressions cron sont des propriétés, et on peut
  les raccourcir au lancement pour observer les deux tâches.

<a id="verifications-8"></a>

### Vérifications

- Tests unitaires Mockito : `ContratSchedulerServiceTest` (2 tests) et `VehiculeSchedulerServiceTest`
  (3 tests, dont le cas du véhicule en maintenance).
- `mvn clean verify` : 6 tests, 0 échec, jar construit.
- Exécution réelle contre la base Docker `autoloc-mysql`, avec les deux tâches toutes les 20 secondes :

```bash
java -jar target/autoloc-api-0.0.1-SNAPSHOT.jar \
  "--autoloc.scheduler.contrats-echeance.cron=*/20 * * * * *" \
  "--autoloc.scheduler.fin-location.cron=10/20 * * * * *"
```

  Une réservation confirmée terminée le 30/11 est passée à `TERMINEE` et son véhicule à
  `DISPONIBLE` ; le contrat d'une réservation se terminant le 02/12 a été signalé comme arrivant à
  échéance sous 48 heures, sans que cette réservation soit clôturée.

```text
[Scheduler véhicules] Réservation #22 terminée, véhicule A8-FIN-31688 : DISPONIBLE
[Scheduler véhicules] 1 location(s) clôturée(s)
[Scheduler contrats] 1 contrat(s) arrivent à échéance sous 48 heures :
  - contrat #30 : réservation #23, fin le 2026-12-02, véhicule A8-ECH-17900, client Ben Salah Amine
```

[↑ Sommaire](#sommaire)

<a id="atelier-9"></a>

## 12. Keyword et JPQL (Atelier 9)

Rendu : [docs/atelier9/Atelier9_Keyword_JPQL_Dhia.pdf](docs/atelier9/Atelier9_Keyword_JPQL_Dhia.pdf).

| Besoin | Type | Endpoint |
|---|---|---|
| Contrats d'un client (nom, prénom) | keyword | `GET /recherches/contrats-client` |
| Réservations d'un client pour un véhicule, fin entre deux dates, décroissant | keyword | `GET /recherches/reservations-client-vehicule` |
| Agences ayant un contrat supérieur à un montant | keyword | `GET /recherches/agences-contrat-superieur` |
| Véhicules disponibles (ville, catégorie, période) | JPQL | `GET /recherches/vehicules-disponibles` |
| Chiffre d'affaires par agence | JPQL | `GET /recherches/chiffre-affaires-agences` |
| Contrats arrivant à échéance sous N heures | JPQL | `GET /recherches/contrats-echeance` |
| Top 5 des clients par nombre de réservations | JPQL | `GET /clients/top-reservations` |

Les réservations ne portant qu'une date, « sous N heures » retient les fins de réservation
jusqu'au jour atteint dans N heures.

[↑ Sommaire](#sommaire)

<a id="atelier-10"></a>

## 13. Spring AOP (Atelier 10)

Rendu : [docs/atelier10/Atelier10_Spring_AOP_Dhia.pdf](docs/atelier10/Atelier10_Spring_AOP_Dhia.pdf).
Réponses de l'activité : [docs/atelier10/reponses.md](docs/atelier10/reponses.md).

`@EnableAspectJAutoProxy` est posé sur la classe principale et les aspects, dans le package
`config`, visent `execution(* tn.esprit.autoloc.service.*.*(..))`.

| Aspect | Advice | Rôle |
|---|---|---|
| `LoggingAspect` | `@Before`, `@After` | nom de la méthode et paramètres à l'entrée, trace à la sortie |
| `PerformanceAspect` | `@Around` | durée d'exécution, avertissement au-delà de 1000 ms |
| `ExceptionHandlingAspect` | `@AfterThrowing` | méthode et exception levée, sans l'intercepter |
| `ResultLoggingAspect` | `@AfterReturning` | résultat des lectures réussies, sur le pointcut nommé `lectures()` (les méthodes `find*`) |

![Journaux des aspects](docs/atelier10/logs-aop.png)

![Journaux @AfterReturning](docs/atelier10/logs-after.png)

[↑ Sommaire](#sommaire)
