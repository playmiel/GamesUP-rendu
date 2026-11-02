# Audit du code reçu (API Spring + API Python)

État analysé : commit `Import du code initial du stagiaire`. Objectif : lister les faiblesses
qui justifient la refonte de l'architecture, avant toute modification.

Légende de gravité : **B** = bloquant (l'application ne peut pas fonctionner),
**M** = majeur (bug, faille ou dette importante), **m** = mineur (convention, lisibilité).

## 1. Constat global

- L'application démarre uniquement si une base MySQL locale est disponible ; sinon le seul test
  (`contextLoads`) échoue (`Communications link failure`, vérifié avec `mvn test`).
- Une fois démarrée, **elle n'expose aucun endpoint** : le seul contrôleur n'est pas un bean Spring.
- Aucune entité JPA, aucune couche service, aucune sécurité, aucun test métier.

## 2. API Spring — architecture et code

| # | Gravité | Fichier | Constat | Conséquence |
|---|---|---|---|---|
| 1 | B | `GameController` | Ni `@RestController` ni `@RequestMapping` | La classe n'est pas détectée : aucun endpoint exposé |
| 2 | B | `GameController` | Accès JDBC brut via `DriverManager` dans le contrôleur | Pas de pool de connexions, pas de transaction, logique SQL dans la couche web (violation SRP) |
| 3 | B | `GameController` / `application.properties` | Deux configurations divergentes : base `gameUP` + mot de passe `password` en dur dans le code, base `GamesUP` + mot de passe vide dans la configuration | Impossible de savoir quelle base est utilisée ; identifiants commités dans le code |
| 4 | B | modèle | Aucune classe annotée `@Entity` alors que `spring-boot-starter-data-jpa` est présent | Hibernate n'est pas utilisé ; la table `jeux` interrogée n'est définie nulle part |
| 5 | M | `GameController` | `catch (SQLException e) { e.printStackTrace(); }` | Erreurs avalées : GET renvoie `[]` en cas de panne, POST renvoie `200` même si l'insertion échoue → ventes perdues sans trace |
| 6 | M | `GameController` | `Statement` + `SELECT *` | Pas de pagination, colonnes implicites ; le POST utilise bien un `PreparedStatement` mais de façon incohérente |
| 7 | M | `GameController` | L'entité est exposée directement en entrée/sortie de l'API | Couplage API ↔ persistance, risque de *mass assignment*, pas de validation |
| 8 | M | `pom.xml` | `spring-boot-starter-security` commenté (mais `spring-security-test` présent) | Aucune authentification, aucun rôle |
| 9 | M | `application.properties` | Compte `root` sans mot de passe, `ddl-auto=update` | Faille de sécurité ; schéma modifié automatiquement en production |
| 10 | M | tests | Un seul test (`contextLoads`) dépendant d'un MySQL réel | Aucune non-régression possible, build rouge sans base |
| 11 | m | `pom.xml` | Spring Boot 3.3.4 (branche plus maintenue), Lombok déclaré mais inutilisé | Dette de maintenance |
| 12 | m | arborescence | Package `com.gamesUP.gamesUP` (majuscules, doublon) ; dossier `target/` livré | Non conforme aux conventions Java / Maven |

## 3. Modèle de données

| # | Gravité | Classe | Constat | Correction prévue |
|---|---|---|---|---|
| 13 | M | toutes | Champs `public` ou sans accesseurs, pas de constructeurs | Encapsulation (Lombok `@Getter/@Setter`) |
| 14 | M | toutes | Identifiants hétérogènes (`int`, `Long`) ou absents (`Avis`, `Category`, `Publisher`, `Purchase`) | `Long id` généré partout |
| 15 | M | `Game` | `auteur` en `String` alors qu'une classe `Author` existe ; `genre` (String) doublonne `category` | Relation `@ManyToMany` vers `Author`, suppression de `genre` |
| 16 | M | `Purchase` | Aucun lien vers l'utilisateur ; trois booléens `paid`/`delivered`/`archived` | `@ManyToOne User`, enum `PurchaseStatus` + indicateur `archived` |
| 17 | M | `PurchaseLine` | Porte `utilisateurId` (mauvais niveau), ids « nus » au lieu de relations, pas de quantité, prix en `double` | `@ManyToOne Purchase` et `Game`, `quantity`, `unitPrice` en `BigDecimal` |
| 18 | B | `User` | Ni email, ni mot de passe, ni rôle | Impossible d'authentifier → ajout `email`, `password` (haché), `role` |
| 19 | M | `Avis` | Non relié à un utilisateur ni à un jeu | Inexploitable pour la recommandation → entité `Review(user, game, rating, comment)` |
| 20 | M | `Inventory` | `HashMap<Game,Integer>` sans `equals/hashCode` sur `Game` | Non mappable proprement → entité `Inventory(game, quantity)` |
| 21 | m | `Wishlist` | Classe vide | `Wishlist(user, games)` |
| 22 | m | toutes | Mélange français / anglais (`nom`, `Avis`, `jeux` / `Game`, `Publisher`), `java.util.Date` | Nommage anglais homogène, `java.time` |

## 4. API Python de recommandation

| # | Gravité | Fichier | Constat |
|---|---|---|---|
| 23 | B | `recommendation.py` | Renvoie trois jeux codés en dur : aucune recommandation réelle |
| 24 | M | `data_loader.py` | Charge un CSV sans jamais être appelé ; aucun jeu de données fourni |
| 25 | M | `main.py` | `except Exception` renvoie le message brut de l'exception au client (fuite d'information) |
| 26 | M | projet | Pas de `requirements.txt`, `readme.md` vide : non reproductible |
| 27 | m | `main.py` | Imports inutilisés (`BaseModel`, `List`) |
| 28 | m | `models.py` | Le contrat renvoie `game_name` : l'API Python n'a pas à connaître le catalogue (source de vérité = API Spring) |

Point positif à conserver : le contrat d'entrée `UserData { user_id, purchases[{game_id, rating}] }`
est pertinent pour un filtrage collaboratif ; il impose côté Spring de relier les avis aux
utilisateurs et aux jeux.

## 5. Décisions de refonte

1. Conserver le projet (pom, wrapper Maven, domaine métier) et refondre l'architecture par étapes
   commitées, pour garder la traçabilité de la reprise.
2. Architecture en couches par fonctionnalité : `controller → service (interface) → repository`,
   DTO en entrée/sortie, mappers dédiés, gestion d'erreurs centralisée.
3. Persistance Hibernate / Spring Data JPA ; MySQL en exécution, H2 pour les tests.
4. Spring Security en mode *stateless* (JWT), rôles `CLIENT` et `ADMIN`.
5. Communication avec l'API Python derrière une interface `RecommendationClient`
   (timeout + solution de repli si l'API Python est indisponible).
