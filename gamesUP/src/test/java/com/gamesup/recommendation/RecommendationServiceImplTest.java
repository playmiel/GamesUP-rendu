package com.gamesup.recommendation;

import static com.gamesup.support.TestData.game;
import static com.gamesup.support.TestData.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ExternalServiceException;
import com.gamesup.game.GameService;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.purchase.PurchaseRepository;
import com.gamesup.recommendation.dto.RecommendationResponse;
import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.RecommendationResult.ScoredGame;
import com.gamesup.recommendation.dto.UserProfile;
import com.gamesup.recommendation.dto.UserProfile.RatedGame;
import com.gamesup.review.Review;
import com.gamesup.review.ReviewRepository;
import com.gamesup.user.Role;
import com.gamesup.wishlist.Wishlist;
import com.gamesup.wishlist.WishlistRepository;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceImplTest {

	@Mock
	private RecommendationClient client;
	@Mock
	private PurchaseRepository purchaseRepository;
	@Mock
	private ReviewRepository reviewRepository;
	@Mock
	private WishlistRepository wishlistRepository;
	@Mock
	private GameService gameService;
	private RecommendationServiceImpl service;

	@BeforeEach
	void setUp() {
		RecommendationProperties properties = new RecommendationProperties("http://reco", Duration.ofSeconds(1),
				Duration.ofSeconds(1), "", 5);
		service = new RecommendationServiceImpl(client, purchaseRepository, reviewRepository, wishlistRepository,
				gameService, properties);
	}

	private static GameResponse response(long id) {
		return GameResponse.from(game(id, "Jeu " + id, "10", 1));
	}

	@Test
	void buildsProfileWithRatingsAndWishlistThenEnrichesGames() {
		Review review = new Review(user(2, Role.CLIENT), game(3, "Pandemic", "40", 1), 5, null);
		Wishlist wishlist = new Wishlist(user(2, Role.CLIENT));
		wishlist.getGames().add(game(9, "Terraforming Mars", "60", 1));
		when(reviewRepository.findByUserId(2L)).thenReturn(List.of(review));
		when(purchaseRepository.findPurchasedGameIds(2L)).thenReturn(List.of(3L, 1L));
		when(wishlistRepository.findByUserId(2L)).thenReturn(Optional.of(wishlist));
		when(client.recommend(any())).thenReturn(new RecommendationResult("knn",
				List.of(new ScoredGame(11L, 0.9), new ScoredGame(14L, 0.8))));
		when(gameService.findAllByIdsInOrder(List.of(11L, 14L))).thenReturn(List.of(response(11), response(14)));

		RecommendationResponse result = service.recommendFor(2L, 50);

		ArgumentCaptor<UserProfile> profile = ArgumentCaptor.forClass(UserProfile.class);
		verify(client).recommend(profile.capture());
		assertThat(profile.getValue().purchases()).containsExactly(new RatedGame(3L, 5), new RatedGame(1L, null));
		assertThat(profile.getValue().wishlist()).containsExactly(9L);
		assertThat(profile.getValue().limit()).isEqualTo(20); // borné
		assertThat(result.source()).isEqualTo("knn");
		assertThat(result.games()).extracting(GameResponse::id).containsExactly(11L, 14L);
	}

	@Test
	void fallsBackToBestSellersWhenEngineIsDown() {
		when(reviewRepository.findByUserId(2L)).thenReturn(List.of());
		when(purchaseRepository.findPurchasedGameIds(2L)).thenReturn(List.of(1L));
		when(wishlistRepository.findByUserId(2L)).thenReturn(Optional.empty());
		when(client.recommend(any())).thenThrow(new ExternalServiceException("down", null));
		when(purchaseRepository.findBestSellingGameIds(any(Pageable.class))).thenReturn(List.of(1L, 5L, 6L));
		when(gameService.findAllByIdsInOrder(List.of(5L, 6L))).thenReturn(List.of(response(5), response(6)));

		RecommendationResponse result = service.recommendFor(2L, null);

		assertThat(result.source()).isEqualTo(RecommendationServiceImpl.FALLBACK_SOURCE);
		assertThat(result.games()).extracting(GameResponse::id).containsExactly(5L, 6L);
	}

	@Test
	void fallsBackWhenEngineReturnsOnlyUnknownGames() {
		when(reviewRepository.findByUserId(2L)).thenReturn(List.of());
		when(purchaseRepository.findPurchasedGameIds(2L)).thenReturn(List.of());
		when(wishlistRepository.findByUserId(2L)).thenReturn(Optional.empty());
		when(client.recommend(any())).thenReturn(new RecommendationResult("test-data", List.of(new ScoredGame(99L, 0))));
		when(gameService.findAllByIdsInOrder(List.of(99L))).thenReturn(List.of());
		when(purchaseRepository.findBestSellingGameIds(any(Pageable.class))).thenReturn(List.of());
		when(gameService.findAllByIdsInOrder(List.of())).thenReturn(List.of());

		assertThat(service.recommendFor(2L, 3).source()).isEqualTo(RecommendationServiceImpl.FALLBACK_SOURCE);
	}

	@Test
	void trainingRequiresData() {
		when(purchaseRepository.findAllInteractions()).thenReturn(List.of());

		assertThatThrownBy(() -> service.trainModel()).isInstanceOf(BusinessRuleException.class);
		verify(client, org.mockito.Mockito.never()).train(anyList());
	}
}
