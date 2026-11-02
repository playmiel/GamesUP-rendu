"""Chargement et préparation des données d'entraînement."""
from typing import Iterable

import pandas as pd

REQUIRED_COLUMNS = {"user_id", "game_id"}


def load_training_data(file_path: str) -> pd.DataFrame:
    """Charge un CSV (user_id, game_id[, rating]) et le nettoie."""
    return prepare_interactions(pd.read_csv(file_path))


def interactions_to_frame(interactions: Iterable) -> pd.DataFrame:
    """Convertit les interactions reçues par l'API (modèles Pydantic) en DataFrame nettoyé."""
    rows = [{"user_id": i.user_id, "game_id": i.game_id, "rating": i.rating} for i in interactions]
    return prepare_interactions(pd.DataFrame(rows, columns=["user_id", "game_id", "rating"]))


def prepare_interactions(frame: pd.DataFrame) -> pd.DataFrame:
    """Valide les colonnes, supprime les lignes invalides et dédoublonne (user_id, game_id)."""
    missing = REQUIRED_COLUMNS - set(frame.columns)
    if missing:
        raise ValueError(f"Colonnes manquantes : {sorted(missing)}")
    data = frame.copy()
    if "rating" not in data.columns:
        data["rating"] = float("nan")
    data = data.dropna(subset=["user_id", "game_id"])
    data["user_id"] = data["user_id"].astype("int64")
    data["game_id"] = data["game_id"].astype("int64")
    data["rating"] = pd.to_numeric(data["rating"], errors="coerce").clip(lower=1, upper=5)
    # Un utilisateur peut acheter plusieurs fois le même jeu : on garde la meilleure note connue
    data = data.groupby(["user_id", "game_id"], as_index=False)["rating"].max()
    return data[["user_id", "game_id", "rating"]]
