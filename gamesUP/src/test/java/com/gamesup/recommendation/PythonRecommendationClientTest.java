package com.gamesup.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ExternalServiceException;
import com.gamesup.purchase.UserGameInteraction;
import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.recommendation.dto.UserProfile;
import com.gamesup.recommendation.dto.UserProfile.RatedGame;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** Vérifie le contrat JSON échangé avec l'API Python (sans démarrer l'API Python). */
class PythonRecommendationClientTest {

	private MockRestServiceServer server;
	private PythonRecommendationClient client;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl("http://reco").defaultHeader("X-API-Key", "secret");
		server = MockRestServiceServer.bindTo(builder).build();
		client = new PythonRecommendationClient(builder.build());
	}

	@Test
	void sendsUserDataInSnakeCaseAndParsesRecommendations() {
		server.expect(requestTo("http://reco/recommendations/"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(header("X-API-Key", "secret"))
				.andExpect(content().json("""
						{"user_id":2,"purchases":[{"game_id":3,"rating":5},{"game_id":1,"rating":null}],
						 "wishlist":[9],"limit":4}""", true))
				.andRespond(withSuccess("""
						{"user_id":2,"strategy":"knn","recommendations":[{"game_id":11,"score":0.68},{"game_id":14,"score":0.5}]}""",
						MediaType.APPLICATION_JSON));

		RecommendationResult result = client.recommend(new UserProfile(2L,
				List.of(new RatedGame(3L, 5), new RatedGame(1L, null)), List.of(9L), 4));

		assertThat(result.strategy()).isEqualTo("knn");
		assertThat(result.games()).extracting(RecommendationResult.ScoredGame::gameId).containsExactly(11L, 14L);
		server.verify();
	}

	@Test
	void serverErrorBecomesExternalServiceException() {
		server.expect(requestTo("http://reco/recommendations/")).andRespond(withServerError());

		assertThatThrownBy(() -> client.recommend(new UserProfile(1L, List.of(), List.of(), 5)))
				.isInstanceOf(ExternalServiceException.class);
	}

	@Test
	void emptyBodyBecomesExternalServiceException() {
		server.expect(requestTo("http://reco/recommendations/")).andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> client.recommend(new UserProfile(1L, List.of(), List.of(), 5)))
				.isInstanceOf(ExternalServiceException.class);
	}

	@Test
	void trainSendsInteractionsAndReadsReport() {
		server.expect(requestTo("http://reco/train"))
				.andExpect(content().json("""
						{"interactions":[{"user_id":1,"game_id":2,"rating":4}]}""", true))
				.andRespond(withSuccess("""
						{"status":"trained","n_users":1,"n_items":2,"n_interactions":3}""", MediaType.APPLICATION_JSON));

		TrainingReport report = client.train(List.of(interaction(1L, 2L, 4)));

		assertThat(report).isEqualTo(new TrainingReport(1, 2, 3));
	}

	@Test
	void trainMapsErrors() {
		server.expect(requestTo("http://reco/train")).andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY));
		assertThatThrownBy(() -> client.train(List.of(interaction(1L, 2L, null))))
				.isInstanceOf(BusinessRuleException.class);

		server.reset();
		server.expect(requestTo("http://reco/train")).andRespond(withServerError());
		assertThatThrownBy(() -> client.train(List.of(interaction(1L, 2L, null))))
				.isInstanceOf(ExternalServiceException.class);
	}

	private static UserGameInteraction interaction(Long userId, Long gameId, Integer rating) {
		return new UserGameInteraction() {
			@Override
			public Long getUserId() {
				return userId;
			}

			@Override
			public Long getGameId() {
				return gameId;
			}

			@Override
			public Integer getRating() {
				return rating;
			}
		};
	}
}
