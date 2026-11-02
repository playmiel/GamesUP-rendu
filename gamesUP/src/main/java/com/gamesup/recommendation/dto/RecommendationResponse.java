package com.gamesup.recommendation.dto;

import com.gamesup.game.dto.GameResponse;
import java.util.List;

/**
 * Recommandations renvoyées au front.
 *
 * @param source knn, popularity ou test-data (API Python), best-sellers (solution de repli)
 */
public record RecommendationResponse(String source, List<GameResponse> games) {
}
