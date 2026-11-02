"""Génère un jeu de données SYNTHÉTIQUE pour tester le modèle en l'absence de vraies données.

Les identifiants 1 à 15 correspondent au catalogue de démonstration de l'API Spring (profil dev).
Chaque utilisateur fictif a un profil de goût dominant ; il achète surtout des jeux de ce profil
et leur donne de meilleures notes. 30 % des achats n'ont pas de note (signal implicite).

Usage : python generate_sample_data.py [nombre_utilisateurs]   -> data/interactions.csv
"""
import os
import sys

import numpy as np
import pandas as pd

PROFILES = {
    "strategie": [1, 4, 9, 13, 15],   # Catan, 7 Wonders, Terraforming Mars, Agricola, Small World
    "famille": [2, 6, 7, 10],         # Aventuriers du Rail, Carcassonne, Splendor, Azul
    "cooperatif": [3, 11, 14],        # Pandemic, L'Île interdite, Hanabi
    "ambiance": [5, 8, 12],           # Dixit, Codenames, Time's Up
}
ALL_GAMES = sorted(game for games in PROFILES.values() for game in games)


def generate(n_users: int = 300, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    rows = []
    for user_id in range(1000, 1000 + n_users):
        profile = rng.choice(list(PROFILES))
        favourites = PROFILES[profile]
        others = [game for game in ALL_GAMES if game not in favourites]
        n_favourites = int(rng.integers(2, len(favourites) + 1))
        n_others = int(rng.integers(0, 3))
        bought = list(rng.choice(favourites, n_favourites, replace=False)) + \
            list(rng.choice(others, n_others, replace=False))
        for game_id in bought:
            liked = game_id in favourites
            rating = int(rng.integers(4, 6)) if liked else int(rng.integers(1, 4))
            rows.append({"user_id": user_id, "game_id": int(game_id),
                         "rating": rating if rng.random() > 0.3 else None})
    return pd.DataFrame(rows, columns=["user_id", "game_id", "rating"])


if __name__ == "__main__":
    users = int(sys.argv[1]) if len(sys.argv) > 1 else 300
    os.makedirs("data", exist_ok=True)
    frame = generate(users)
    frame.to_csv("data/interactions.csv", index=False)
    print(f"{len(frame)} interactions générées pour {users} utilisateurs -> data/interactions.csv")
