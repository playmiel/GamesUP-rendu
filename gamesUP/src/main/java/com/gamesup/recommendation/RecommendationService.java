package com.gamesup.recommendation;

import com.gamesup.recommendation.dto.RecommendationResponse;
import com.gamesup.recommendation.dto.TrainingReport;

public interface RecommendationService {

	/** Recommandations du moteur ; en cas d'indisponibilité, meilleures ventes (le site reste fonctionnel). */
	RecommendationResponse recommendFor(Long userId, Integer limit);

	/** Envoie toutes les interactions client / jeu à l'API Python pour (ré)entraîner le modèle. */
	TrainingReport trainModel();
}
