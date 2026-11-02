package com.gamesup.recommendation;

import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.recommendation.dto.UserProfile;
import com.gamesup.purchase.UserGameInteraction;
import java.util.List;

/**
 * Port vers le moteur de recommandation. Le service métier ne dépend que de cette interface
 * (inversion de dépendance) : l'implémentation HTTP peut être remplacée ou simulée dans les tests.
 */
public interface RecommendationClient {

	RecommendationResult recommend(UserProfile profile);

	TrainingReport train(List<UserGameInteraction> interactions);
}
