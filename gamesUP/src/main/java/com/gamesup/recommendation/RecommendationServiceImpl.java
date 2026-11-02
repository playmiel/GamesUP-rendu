package com.gamesup.recommendation;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ExternalServiceException;
import com.gamesup.game.Game;
import com.gamesup.game.GameService;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.purchase.PurchaseRepository;
import com.gamesup.purchase.UserGameInteraction;
import com.gamesup.recommendation.dto.RecommendationResponse;
import com.gamesup.recommendation.dto.RecommendationResult;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.recommendation.dto.UserProfile;
import com.gamesup.recommendation.dto.UserProfile.RatedGame;
import com.gamesup.review.Review;
import com.gamesup.review.ReviewRepository;
import com.gamesup.wishlist.WishlistRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Orchestration Spring ↔ Python. Volontairement non transactionnel : aucune connexion à la base
 * n'est retenue pendant l'appel HTTP (chaque lecture utilise sa propre transaction courte).
 */
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

	static final String FALLBACK_SOURCE = "best-sellers";
	private static final int MAX_LIMIT = 20;
	private static final Logger LOG = LoggerFactory.getLogger(RecommendationServiceImpl.class);

	private final RecommendationClient recommendationClient;
	private final PurchaseRepository purchaseRepository;
	private final ReviewRepository reviewRepository;
	private final WishlistRepository wishlistRepository;
	private final GameService gameService;
	private final RecommendationProperties properties;

	@Override
	public RecommendationResponse recommendFor(Long userId, Integer limit) {
		int size = Math.clamp(limit == null ? properties.defaultLimit() : limit, 1, MAX_LIMIT);
		UserProfile profile = buildProfile(userId, size);
		try {
			RecommendationResult result = recommendationClient.recommend(profile);
			List<GameResponse> games = gameService.findAllByIdsInOrder(
					result.games().stream().map(RecommendationResult.ScoredGame::gameId).toList());
			if (!games.isEmpty()) {
				return new RecommendationResponse(result.strategy(), games.stream().limit(size).toList());
			}
		} catch (ExternalServiceException ex) {
			LOG.warn("Recommandations indisponibles pour l'utilisateur {} : repli sur les meilleures ventes", userId);
		}
		return bestSellers(profile, size);
	}

	@Override
	public TrainingReport trainModel() {
		List<UserGameInteraction> interactions = purchaseRepository.findAllInteractions();
		if (interactions.isEmpty()) {
			throw new BusinessRuleException("Aucun achat enregistré : impossible d'entraîner le modèle");
		}
		return recommendationClient.train(interactions);
	}

	UserProfile buildProfile(Long userId, int limit) {
		Map<Long, Integer> ratings = reviewRepository.findByUserId(userId).stream()
				.collect(Collectors.toMap(review -> review.getGame().getId(), Review::getRating, (a, b) -> b));
		List<RatedGame> purchases = purchaseRepository.findPurchasedGameIds(userId).stream()
				.map(gameId -> new RatedGame(gameId, ratings.get(gameId)))
				.toList();
		List<Long> wishlist = wishlistRepository.findByUserId(userId)
				.map(w -> w.getGames().stream().map(Game::getId).toList())
				.orElse(List.of());
		return new UserProfile(userId, purchases, wishlist, limit);
	}

	private RecommendationResponse bestSellers(UserProfile profile, int size) {
		Set<Long> alreadyOwned = new HashSet<>(profile.wishlist());
		profile.purchases().forEach(p -> alreadyOwned.add(p.gameId()));
		List<Long> ids = purchaseRepository.findBestSellingGameIds(PageRequest.of(0, size + alreadyOwned.size()))
				.stream()
				.filter(id -> !alreadyOwned.contains(id))
				.limit(size)
				.toList();
		return new RecommendationResponse(FALLBACK_SOURCE, gameService.findAllByIdsInOrder(ids));
	}
}
