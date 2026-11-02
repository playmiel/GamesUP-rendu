# API de recommandation GamesUP (FastAPI + KNN)

API Python appelée par l'API Spring pour proposer des jeux à un client à partir de son historique.

## Installation et lancement

```bash
python -m venv .venv
.venv\Scripts\activate          # Windows  (Linux/macOS : source .venv/bin/activate)
pip install -r requirements.txt
uvicorn main:app --port 8000     # documentation : http://localhost:8000/docs
```

Variables d'environnement facultatives :

| Variable | Rôle | Défaut |
|---|---|---|
| `RECO_MODEL_PATH` | Fichier du modèle sauvegardé | `models/knn_model.joblib` |
| `RECO_API_KEY` | Si défini, l'en-tête `X-API-Key` est exigé (même valeur côté Spring) | aucun |

## Endpoints

| Méthode | Chemin | Rôle |
|---|---|---|
| GET | `/` | État de l'API et du modèle (`model_trained`) |
| POST | `/recommendations/` | Recommandations pour un utilisateur |
| POST | `/train` | Entraîne le modèle avec les interactions envoyées par l'API Spring |

Exemple de requête (envoyée par Spring) :

```json
{ "user_id": 2, "purchases": [{"game_id": 3, "rating": 5}, {"game_id": 2, "rating": null}],
  "wishlist": [9], "limit": 5 }
```

Réponse :

```json
{ "user_id": 2, "strategy": "knn",
  "recommendations": [{"game_id": 14, "score": 0.69}, {"game_id": 11, "score": 0.68}] }
```

`strategy` vaut `knn` (modèle entraîné), `popularity` (aucun jeu de l'historique n'est connu du
modèle : cold start) ou `test-data` (modèle pas encore entraîné : données de test).

## Algorithme

Filtrage collaboratif **item-based** avec `sklearn.neighbors.NearestNeighbors` (distance cosinus) :

1. matrice creuse jeux × utilisateurs, valeur = note de 1 à 5 (un achat sans avis vaut 3) ;
2. le KNN trouve pour chaque jeu ses voisins : les jeux achetés et appréciés par les mêmes clients ;
3. chaque jeu de l'historique du client vote pour ses voisins (similarité × note / 5 ; un jeu de la
   liste de souhaits compte pour 0,6) ; les jeux déjà achetés ou souhaités sont exclus ;
4. si la liste est incomplète, elle est complétée par les jeux les plus populaires.

Choix de l'item-based plutôt que du user-based : un nouveau client ayant acheté un seul jeu reçoit
immédiatement des recommandations sans ré-entraîner le modèle, et les similarités entre jeux sont
plus stables que celles entre clients.

## Données nécessaires

| Donnée | Source (API Spring) | Usage |
|---|---|---|
| Achats (client, jeu) | lignes de commande non annulées | signal implicite, cœur du modèle |
| Notes 1 à 5 | avis vérifiés (client ayant acheté le jeu) | pondère l'intérêt |
| Liste de souhaits | wishlist | signal faible au moment de la prédiction |
| Caractéristiques des jeux (catégorie, éditeur, auteurs, joueurs, âge) | catalogue | piste d'évolution : modèle hybride (contenu) pour le cold start |

Un filtrage collaboratif devient pertinent à partir de quelques centaines de clients ayant chacun
plusieurs achats. En attendant, `generate_sample_data.py` produit un jeu **synthétique** (300 clients
fictifs, profils de goûts stratégie / famille / coopératif / ambiance) pour valider la chaîne :

```bash
python generate_sample_data.py   # -> data/interactions.csv
python train.py                  # -> models/knn_model.joblib
```

En production, l'entraînement est déclenché par l'API Spring (`POST /api/recommendations/model/train`,
rôle ADMIN), qui envoie les interactions réelles à `POST /train`.
