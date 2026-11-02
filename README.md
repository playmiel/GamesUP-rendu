# GamesUP — API Spring + API de recommandation Python

Reprise et refonte de l'API du stagiaire pour la boutique de jeux de société GamesUP.

| Dossier | Contenu |
|---|---|
| `gamesUP/` | API REST Spring Boot 3.5 (Java 21) : catalogue, recherche, comptes, commandes, avis, liste de souhaits, sécurité JWT |
| `recommendation-api/` | API FastAPI : recommandations par KNN (scikit-learn) — voir son [readme](recommendation-api/readme.md) |
| `docs/` | Audit du code reçu ; documentation technique (diagrammes, SOLID, couverture) |

L'historique Git retrace la reprise étape par étape : le premier commit contient le code reçu sans
modification, les suivants la refonte (`git log --oneline`).

## Démarrage rapide (sans MySQL)

```bash
# 1. API de recommandation (port 8000)
cd recommendation-api
python -m venv .venv && .venv\Scripts\activate      # Linux/macOS : source .venv/bin/activate
pip install -r requirements.txt
python generate_sample_data.py && python train.py   # facultatif : sinon l'API renvoie des données de test
uvicorn main:app --port 8000

# 2. API Spring (port 8080), profil "dev" : base H2 en mémoire + données de démonstration
cd gamesUP
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev     # Windows : mvnw.cmd ...
```

- Swagger UI : http://localhost:8080/swagger-ui.html (bouton *Authorize* : coller le jeton)
- Comptes de démonstration : `admin@gamesup.fr` / `Admin123!` et `client@gamesup.fr` / `Client123!`

## Exécution avec MySQL

Profil par défaut. Variables d'environnement (valeurs par défaut entre parenthèses) :

| Variable | Rôle |
|---|---|
| `MYSQL_HOST` (`localhost`), `MYSQL_PORT` (`3306`), `MYSQL_DATABASE` (`gamesup`) | Connexion MySQL |
| `MYSQL_USER` (`gamesup`), `MYSQL_PASSWORD` | Identifiants MySQL |
| `JPA_DDL_AUTO` (`update`) | `validate` en production |
| `JWT_SECRET` | Clé HMAC Base64 ≥ 32 octets (`openssl rand -base64 32`) — **obligatoire en production** |
| `JWT_EXPIRATION` (`PT2H`) | Durée de validité du jeton |
| `ADMIN_EMAIL` (`admin@gamesup.fr`), `ADMIN_PASSWORD` | Création du premier administrateur au démarrage |
| `CORS_ALLOWED_ORIGINS` (`http://localhost:4200`) | Origine du front Angular |
| `RECO_API_URL` (`http://localhost:8000`), `RECO_API_KEY` | API Python et clé partagée facultative |

## Endpoints principaux

| Ressource | Public | Client connecté | Administrateur |
|---|---|---|---|
| `POST /api/auth/register`, `/api/auth/login` | ✔ | | |
| `GET /api/games` (recherche : `name`, `categoryId`, `publisherId`, `authorId`, `minPrice`, `maxPrice`, `players`, `age`, `inStock`, `page`, `size`, `sort`) | ✔ | | |
| `GET /api/games/{id}`, `/api/categories`, `/api/publishers`, `/api/authors` | ✔ | | |
| `POST/PUT/DELETE` jeux, catégories, éditeurs, auteurs | | | ✔ |
| `GET/PUT /api/inventory` (stocks) | | | ✔ |
| `GET /api/users/me` | | ✔ | ✔ |
| `GET/DELETE /api/users`, `PUT /api/users/{id}/role` | | | ✔ |
| `POST /api/purchases`, `GET /api/purchases/me`, `POST /api/purchases/{id}/cancel` | | ✔ | ✔ |
| `GET /api/purchases`, `PATCH /api/purchases/{id}/status`, `/archive` | | | ✔ |
| `GET /api/games/{id}/reviews` | ✔ | | |
| `POST /api/games/{id}/reviews`, `PUT/DELETE /api/reviews/{id}` | | ✔ (auteur) | ✔ (suppression) |
| `GET/PUT/DELETE /api/wishlist/games/{gameId}` | | ✔ | |
| `GET /api/recommendations?limit=5` | | ✔ | ✔ |
| `POST /api/recommendations/model/train` | | | ✔ |

Les erreurs suivent le format RFC 9457 (`application/problem+json`) : 400 validation, 401, 403,
404, 409 conflit, 422 règle métier (stock, statut…), 503 moteur de recommandation indisponible.

## Tests et couverture

```bash
cd gamesUP
./mvnw verify      # tests unitaires + intégration, échec si couverture des lignes < 70 %
```

Rapport JaCoCo : `gamesUP/target/site/jacoco/index.html`. Seule l'API Spring est testée (consigne).
