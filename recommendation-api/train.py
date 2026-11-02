"""Entraînement hors ligne à partir d'un fichier CSV.

Usage : python train.py [chemin_du_csv]   (par défaut data/interactions.csv)
"""
import sys

import recommendation
from data_loader import load_training_data

if __name__ == "__main__":
    path = sys.argv[1] if len(sys.argv) > 1 else "data/interactions.csv"
    model = recommendation.train(load_training_data(path))
    print(f"Modèle entraîné : {model.n_users} utilisateurs, {len(model.item_ids)} jeux, "
          f"{model.n_interactions} interactions -> {recommendation.MODEL_PATH}")
