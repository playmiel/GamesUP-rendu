"""Contrats d'échange (Pydantic) entre l'API Spring et l'API de recommandation."""
from typing import List, Optional

from pydantic import BaseModel, Field


class UserPurchase(BaseModel):
    """Jeu acheté par l'utilisateur. La note (1 à 5) est facultative : un achat sans avis
    est un signal implicite, traité avec une note par défaut."""
    game_id: int
    rating: Optional[float] = Field(default=None, ge=1, le=5)


class UserData(BaseModel):
    """Profil envoyé par l'API Spring pour obtenir des recommandations."""
    user_id: int
    purchases: List[UserPurchase] = Field(default_factory=list)
    wishlist: List[int] = Field(default_factory=list)
    limit: int = Field(default=5, ge=1, le=50)


class Recommendation(BaseModel):
    game_id: int
    score: float


class RecommendationResponse(BaseModel):
    user_id: int
    # knn : modèle entraîné ; popularity : utilisateur sans historique exploitable ;
    # test-data : modèle pas encore entraîné (données de test)
    strategy: str
    recommendations: List[Recommendation]


class Interaction(BaseModel):
    """Ligne du jeu d'entraînement : un utilisateur a acheté (et éventuellement noté) un jeu."""
    user_id: int
    game_id: int
    rating: Optional[float] = Field(default=None, ge=1, le=5)


class TrainRequest(BaseModel):
    interactions: List[Interaction] = Field(min_length=1)


class TrainResponse(BaseModel):
    status: str
    n_users: int
    n_items: int
    n_interactions: int
