"""Moteur de recommandation : filtrage collaboratif item-based avec un modèle KNN.

Principe
--------
1. On construit la matrice jeux x utilisateurs (valeur = note de 1 à 5 ; un achat sans avis
   vaut IMPLICIT_RATING).
2. Un modèle ``NearestNeighbors`` (distance cosinus) apprend, pour chaque jeu, les jeux
   « voisins », c'est-à-dire achetés et appréciés par les mêmes personnes.
3. Pour un utilisateur, chaque jeu de son historique « vote » pour ses voisins, pondéré par la
   similarité et par la note donnée. Les jeux déjà achetés ou déjà en liste de souhaits sont exclus.

Cas particuliers
----------------
* utilisateur sans historique connu du modèle (cold start) : jeux les plus populaires ;
* modèle pas encore entraîné : données de test (comportement attendu tant que les vraies
  données ne sont pas disponibles).
"""
from __future__ import annotations

import os
from dataclasses import dataclass, field
from datetime import datetime, timezone
from typing import Dict, List, Optional, Tuple

import joblib
import numpy as np
import pandas as pd
from scipy.sparse import csr_matrix
from sklearn.neighbors import NearestNeighbors

from models import Recommendation, RecommendationResponse, UserData

IMPLICIT_RATING = 3.0     # valeur d'un achat sans avis
WISHLIST_WEIGHT = 0.6     # un souhait est un signal plus faible qu'un achat
DEFAULT_NEIGHBORS = 10    # nombre de voisins retenus par jeu
TEST_DATA_GAME_IDS = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]

MODEL_PATH = os.getenv("RECO_MODEL_PATH", os.path.join(os.path.dirname(__file__), "models", "knn_model.joblib"))


@dataclass
class KnnRecommender:
    n_neighbors: int = DEFAULT_NEIGHBORS
    model: Optional[NearestNeighbors] = None
    item_ids: np.ndarray = field(default_factory=lambda: np.array([], dtype=np.int64))
    item_index: Dict[int, int] = field(default_factory=dict)
    item_vectors: Optional[csr_matrix] = None
    popularity: List[Tuple[int, float]] = field(default_factory=list)
    n_users: int = 0
    n_interactions: int = 0
    trained_at: Optional[str] = None

    @property
    def is_trained(self) -> bool:
        return self.model is not None

    # ------------------------------------------------------------------ entraînement
    def fit(self, interactions: pd.DataFrame) -> "KnnRecommender":
        """Entraîne le modèle à partir d'un DataFrame (user_id, game_id, rating)."""
        data = interactions.copy()
        data["value"] = data["rating"].fillna(IMPLICIT_RATING).astype(float)
        if data["game_id"].nunique() < 2:
            raise ValueError("Au moins deux jeux différents sont nécessaires pour entraîner le modèle")

        user_codes, user_uniques = pd.factorize(data["user_id"], sort=True)
        item_codes, item_uniques = pd.factorize(data["game_id"], sort=True)
        # matrice creuse jeux x utilisateurs : chaque ligne est le « profil » d'un jeu
        self.item_vectors = csr_matrix(
            (data["value"].to_numpy(), (item_codes, user_codes)),
            shape=(len(item_uniques), len(user_uniques)))
        self.item_ids = np.asarray(item_uniques, dtype=np.int64)
        self.item_index = {int(game_id): position for position, game_id in enumerate(self.item_ids)}

        neighbors = min(self.n_neighbors + 1, len(self.item_ids))  # +1 : le jeu lui-même
        self.model = NearestNeighbors(n_neighbors=neighbors, metric="cosine", algorithm="brute")
        self.model.fit(self.item_vectors)

        # popularité = nombre d'acheteurs x note moyenne (repli pour le cold start)
        stats = data.groupby("game_id")["value"].agg(["count", "mean"])
        stats["score"] = stats["count"] * stats["mean"]
        self.popularity = [(int(game_id), float(score))
                           for game_id, score in stats["score"].sort_values(ascending=False).items()]
        self.n_users = len(user_uniques)
        self.n_interactions = len(data)
        self.trained_at = datetime.now(timezone.utc).isoformat()
        return self

    # ------------------------------------------------------------------ prédiction
    def recommend(self, user: UserData) -> RecommendationResponse:
        excluded = {p.game_id for p in user.purchases} | set(user.wishlist)
        if not self.is_trained:
            return self._response(user, "test-data", [
                Recommendation(game_id=game_id, score=0.0)
                for game_id in TEST_DATA_GAME_IDS if game_id not in excluded][:user.limit])

        seeds = [(p.game_id, (p.rating or IMPLICIT_RATING) / 5.0) for p in user.purchases]
        seeds += [(game_id, WISHLIST_WEIGHT) for game_id in user.wishlist]
        seeds = [(game_id, weight) for game_id, weight in seeds if game_id in self.item_index]
        if not seeds:
            return self._response(user, "popularity", self._popular(excluded, user.limit))

        scores: Dict[int, float] = {}
        rows = [self.item_index[game_id] for game_id, _ in seeds]
        distances, indices = self.model.kneighbors(self.item_vectors[rows])
        for (_, weight), row_distances, row_indices in zip(seeds, distances, indices):
            for distance, index in zip(row_distances, row_indices):
                candidate = int(self.item_ids[index])
                similarity = 1.0 - float(distance)
                if candidate in excluded or similarity <= 0:
                    continue
                scores[candidate] = scores.get(candidate, 0.0) + similarity * weight

        ranked = sorted(scores.items(), key=lambda item: item[1], reverse=True)[:user.limit]
        recommendations = [Recommendation(game_id=g, score=round(s, 4)) for g, s in ranked]
        if len(recommendations) < user.limit:  # complète avec les jeux populaires
            known = excluded | {r.game_id for r in recommendations}
            recommendations += self._popular(known, user.limit - len(recommendations))
        return self._response(user, "knn", recommendations)

    def _popular(self, excluded: set, limit: int) -> List[Recommendation]:
        return [Recommendation(game_id=game_id, score=round(score, 4))
                for game_id, score in self.popularity if game_id not in excluded][:limit]

    @staticmethod
    def _response(user: UserData, strategy: str, recommendations: List[Recommendation]) -> RecommendationResponse:
        return RecommendationResponse(user_id=user.user_id, strategy=strategy, recommendations=recommendations)

    # ------------------------------------------------------------------ persistance
    def save(self, path: str = MODEL_PATH) -> None:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        joblib.dump(self, path)

    @staticmethod
    def load(path: str = MODEL_PATH) -> "KnnRecommender":
        """Charge le modèle sauvegardé ; renvoie un modèle non entraîné s'il n'existe pas encore."""
        if os.path.exists(path):
            return joblib.load(path)
        return KnnRecommender()


# Instance utilisée par l'API (remplacée après chaque entraînement)
recommender = KnnRecommender.load()


def generate_recommendations(user_data: UserData) -> RecommendationResponse:
    """Point d'entrée conservé du code d'origine."""
    return recommender.recommend(user_data)


def train(interactions: pd.DataFrame, path: str = MODEL_PATH) -> KnnRecommender:
    """Entraîne un nouveau modèle, le sauvegarde puis le met en service."""
    global recommender
    model = KnnRecommender().fit(interactions)
    model.save(path)
    recommender = model
    return model
