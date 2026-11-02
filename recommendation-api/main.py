"""API de recommandation GamesUP (FastAPI).

Lancement : uvicorn main:app --port 8000
Documentation interactive : http://localhost:8000/docs
"""
import logging
import os

from fastapi import Depends, FastAPI, Header, HTTPException

import recommendation
from data_loader import interactions_to_frame
from models import RecommendationResponse, TrainRequest, TrainResponse, UserData

logger = logging.getLogger("recommendation-api")
API_KEY = os.getenv("RECO_API_KEY")

app = FastAPI(title="GamesUP - API de recommandation", version="1.0.0")


def check_api_key(x_api_key: str | None = Header(default=None)) -> None:
    """Si RECO_API_KEY est défini, seuls les appels portant la bonne clé (l'API Spring) sont acceptés."""
    if API_KEY and x_api_key != API_KEY:
        raise HTTPException(status_code=401, detail="Clé d'API invalide")


# Endpoint de base pour tester que l'API est en ligne
@app.get("/")
async def root():
    model = recommendation.recommender
    return {"message": "API de recommandation en ligne", "model_trained": model.is_trained,
            "trained_at": model.trained_at}


# Endpoint pour envoyer les données d'utilisateur et récupérer des recommandations
@app.post("/recommendations/", response_model=RecommendationResponse, dependencies=[Depends(check_api_key)])
async def get_recommendations(data: UserData):
    try:
        return recommendation.generate_recommendations(data)
    except Exception:  # message générique : aucun détail interne n'est renvoyé au client
        logger.exception("Erreur lors du calcul des recommandations")
        raise HTTPException(status_code=500, detail="Erreur lors du calcul des recommandations")


# Entraînement (ou ré-entraînement) du modèle à partir des interactions envoyées par l'API Spring
@app.post("/train", response_model=TrainResponse, dependencies=[Depends(check_api_key)])
async def train_model(request: TrainRequest):
    try:
        model = recommendation.train(interactions_to_frame(request.interactions))
    except ValueError as error:
        raise HTTPException(status_code=422, detail=str(error))
    return TrainResponse(status="trained", n_users=model.n_users, n_items=len(model.item_ids),
                         n_interactions=model.n_interactions)
