package com.gamesup.review;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.common.exception.ForbiddenOperationException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.purchase.PurchaseRepository;
import com.gamesup.review.dto.ReviewRequest;
import com.gamesup.review.dto.ReviewResponse;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

	private final ReviewRepository reviewRepository;
	private final GameRepository gameRepository;
	private final UserRepository userRepository;
	private final PurchaseRepository purchaseRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<ReviewResponse> findByGame(Long gameId, Pageable pageable) {
		if (!gameRepository.existsById(gameId)) {
			throw new ResourceNotFoundException("Jeu", gameId);
		}
		return reviewRepository.findByGameId(gameId, pageable).map(ReviewResponse::from);
	}

	@Override
	public ReviewResponse create(Long userId, Long gameId, ReviewRequest request) {
		Game game = gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Jeu", gameId));
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));
		if (!purchaseRepository.hasPurchased(userId, gameId)) {
			throw new BusinessRuleException("Seuls les clients ayant acheté ce jeu peuvent le noter");
		}
		if (reviewRepository.existsByUserIdAndGameId(userId, gameId)) {
			throw new ConflictException("Vous avez déjà donné votre avis sur ce jeu");
		}
		return ReviewResponse.from(reviewRepository.save(new Review(user, game, request.rating(), request.comment())));
	}

	@Override
	public ReviewResponse update(Long reviewId, Long requesterId, ReviewRequest request) {
		Review review = getEntity(reviewId);
		if (!review.getUser().getId().equals(requesterId)) {
			throw new ForbiddenOperationException("Seul l'auteur d'un avis peut le modifier");
		}
		review.setRating(request.rating());
		review.setComment(request.comment());
		return ReviewResponse.from(review);
	}

	@Override
	public void delete(Long reviewId, Long requesterId, boolean requesterIsAdmin) {
		Review review = getEntity(reviewId);
		if (!requesterIsAdmin && !review.getUser().getId().equals(requesterId)) {
			throw new ForbiddenOperationException("Seul l'auteur d'un avis ou un administrateur peut le supprimer");
		}
		reviewRepository.delete(review);
	}

	private Review getEntity(Long id) {
		return reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Avis", id));
	}
}
