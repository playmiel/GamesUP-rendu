package com.gamesup.recommendation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.common.exception.ExternalServiceException;
import com.gamesup.purchase.UserGameInteraction;
import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.RecommendationResult.ScoredGame;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.recommendation.dto.UserProfile;
import com.gamesup.support.IntegrationTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Chaîne complète côté Spring ; seul l'appel HTTP vers l'API Python est simulé. */
class RecommendationIntegrationTest extends IntegrationTest {

	@MockitoBean
	private RecommendationClient recommendationClient;

	@Test
	void recommendationsAreBuiltFromRealPurchasesAndReviews() throws Exception {
		String admin = adminToken();
		long pandemic = createGame(admin, "Pandemic", "39.90", 5);
		long hanabi = createGame(admin, "Hanabi", "9.90", 5);
		String client = registerClient("client@test.fr");
		perform(post("/api/purchases"), client, Map.of("lines", List.of(Map.of("gameId", pandemic, "quantity", 1))));
		perform(post("/api/games/" + pandemic + "/reviews"), client, Map.of("rating", 5));
		when(recommendationClient.recommend(any()))
				.thenReturn(new RecommendationResult("knn", List.of(new ScoredGame(hanabi, 0.9))));

		perform(get("/api/recommendations").param("limit", "3"), client, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.source").value("knn"))
				.andExpect(jsonPath("$.games[0].name").value("Hanabi"));

		ArgumentCaptor<UserProfile> profile = ArgumentCaptor.forClass(UserProfile.class);
		verify(recommendationClient).recommend(profile.capture());
		org.assertj.core.api.Assertions.assertThat(profile.getValue().purchases())
				.containsExactly(new UserProfile.RatedGame(pandemic, 5));
	}

	@Test
	void bestSellersWhenEngineIsUnavailable() throws Exception {
		String admin = adminToken();
		long catan = createGame(admin, "Catan", "39.90", 5);
		long dixit = createGame(admin, "Dixit", "29.90", 5);
		String buyer = registerClient("buyer@test.fr");
		perform(post("/api/purchases"), buyer, Map.of("lines", List.of(Map.of("gameId", catan, "quantity", 3),
				Map.of("gameId", dixit, "quantity", 1))));
		when(recommendationClient.recommend(any())).thenThrow(new ExternalServiceException("down", null));

		perform(get("/api/recommendations"), registerClient("new@test.fr"), null)
				.andExpect(jsonPath("$.source").value("best-sellers"))
				.andExpect(jsonPath("$.games[0].name").value("Catan"))
				.andExpect(jsonPath("$.games[1].name").value("Dixit"));
		perform(get("/api/recommendations"), null, null).andExpect(status().isUnauthorized());
	}

	@Test
	void adminTrainsModelWithAllInteractions() throws Exception {
		String admin = adminToken();
		long catan = createGame(admin, "Catan", "39.90", 5);
		String client = registerClient("client@test.fr");

		perform(post("/api/recommendations/model/train"), admin, null).andExpect(status().isUnprocessableEntity());

		perform(post("/api/purchases"), client, Map.of("lines", List.of(Map.of("gameId", catan, "quantity", 1))));
		perform(post("/api/games/" + catan + "/reviews"), client, Map.of("rating", 4));
		when(recommendationClient.train(anyList())).thenReturn(new TrainingReport(1, 1, 1));

		perform(post("/api/recommendations/model/train"), client, null).andExpect(status().isForbidden());
		perform(post("/api/recommendations/model/train"), admin, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.interactions").value(1));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<UserGameInteraction>> sent = ArgumentCaptor.forClass(List.class);
		verify(recommendationClient).train(sent.capture());
		org.assertj.core.api.Assertions.assertThat(sent.getValue()).singleElement()
				.satisfies(i -> {
					org.assertj.core.api.Assertions.assertThat(i.getGameId()).isEqualTo(catan);
					org.assertj.core.api.Assertions.assertThat(i.getRating()).isEqualTo(4);
				});
	}

	@Test
	void trainingReturns503WhenEngineIsDown() throws Exception {
		String admin = adminToken();
		long catan = createGame(admin, "Catan", "39.90", 5);
		perform(post("/api/purchases"), registerClient("client@test.fr"),
				Map.of("lines", List.of(Map.of("gameId", catan, "quantity", 1))));
		when(recommendationClient.train(anyList())).thenThrow(new ExternalServiceException("down", null));

		perform(post("/api/recommendations/model/train"), admin, null).andExpect(status().isServiceUnavailable());
	}
}
