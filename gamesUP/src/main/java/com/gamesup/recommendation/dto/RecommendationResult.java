package com.gamesup.recommendation.dto;

import java.util.List;

/** Réponse brute du moteur : identifiants de jeux classés et stratégie utilisée. */
public record RecommendationResult(String strategy, List<ScoredGame> games) {

	public record ScoredGame(Long gameId, double score) {
	}
}
