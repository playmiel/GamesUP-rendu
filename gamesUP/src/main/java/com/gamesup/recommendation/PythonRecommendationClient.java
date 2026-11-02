package com.gamesup.recommendation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ExternalServiceException;
import com.gamesup.purchase.UserGameInteraction;
import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.RecommendationResult.ScoredGame;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.recommendation.dto.UserProfile;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Adaptateur HTTP vers l'API FastAPI. Les records imbriqués reproduisent exactement son contrat
 * JSON (snake_case) : le reste de l'application n'en dépend pas.
 */
@Component
public class PythonRecommendationClient implements RecommendationClient {

	private final RestClient restClient;

	public PythonRecommendationClient(RestClient recommendationRestClient) {
		this.restClient = recommendationRestClient;
	}

	@Override
	public RecommendationResult recommend(UserProfile profile) {
		PythonUserData body = new PythonUserData(profile.userId(),
				profile.purchases().stream().map(p -> new PythonPurchase(p.gameId(), p.rating())).toList(),
				profile.wishlist(), profile.limit());
		try {
			PythonRecommendationResponse response = restClient.post()
					.uri("/recommendations/")
					.contentType(MediaType.APPLICATION_JSON)
					.body(body)
					.retrieve()
					.body(PythonRecommendationResponse.class);
			if (response == null || response.recommendations() == null) {
				throw new ExternalServiceException("Réponse vide du moteur de recommandation", null);
			}
			return new RecommendationResult(response.strategy(), response.recommendations().stream()
					.map(r -> new ScoredGame(r.gameId(), r.score()))
					.toList());
		} catch (RestClientException ex) {
			throw new ExternalServiceException("Moteur de recommandation indisponible", ex);
		}
	}

	@Override
	public TrainingReport train(List<UserGameInteraction> interactions) {
		PythonTrainRequest body = new PythonTrainRequest(interactions.stream()
				.map(i -> new PythonInteraction(i.getUserId(), i.getGameId(), i.getRating()))
				.toList());
		try {
			PythonTrainResponse response = restClient.post()
					.uri("/train")
					.contentType(MediaType.APPLICATION_JSON)
					.body(body)
					.retrieve()
					.body(PythonTrainResponse.class);
			if (response == null) {
				throw new ExternalServiceException("Réponse vide du moteur de recommandation", null);
			}
			return new TrainingReport(response.users(), response.items(), response.interactions());
		} catch (RestClientResponseException ex) {
			if (ex.getStatusCode().isSameCodeAs(HttpStatus.UNPROCESSABLE_ENTITY)) {
				throw new BusinessRuleException("Données insuffisantes pour entraîner le modèle");
			}
			throw new ExternalServiceException("Moteur de recommandation en erreur", ex);
		} catch (RestClientException ex) {
			throw new ExternalServiceException("Moteur de recommandation indisponible", ex);
		}
	}

	// ----- Contrat JSON de l'API Python -----

	record PythonPurchase(@JsonProperty("game_id") Long gameId, Integer rating) {
	}

	record PythonUserData(@JsonProperty("user_id") Long userId, List<PythonPurchase> purchases, List<Long> wishlist,
			int limit) {
	}

	record PythonRecommendation(@JsonProperty("game_id") Long gameId, double score) {
	}

	record PythonRecommendationResponse(@JsonProperty("user_id") Long userId, String strategy,
			List<PythonRecommendation> recommendations) {
	}

	record PythonInteraction(@JsonProperty("user_id") Long userId, @JsonProperty("game_id") Long gameId,
			Integer rating) {
	}

	record PythonTrainRequest(List<PythonInteraction> interactions) {
	}

	record PythonTrainResponse(String status, @JsonProperty("n_users") int users, @JsonProperty("n_items") int items,
			@JsonProperty("n_interactions") int interactions) {
	}
}
