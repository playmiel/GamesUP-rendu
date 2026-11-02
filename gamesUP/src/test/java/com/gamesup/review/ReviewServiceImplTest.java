package com.gamesup.review;

import static com.gamesup.support.TestData.game;
import static com.gamesup.support.TestData.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.common.exception.ForbiddenOperationException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.purchase.PurchaseRepository;
import com.gamesup.review.dto.ReviewRequest;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

	@Mock
	private ReviewRepository reviewRepository;
	@Mock
	private GameRepository gameRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private PurchaseRepository purchaseRepository;
	@InjectMocks
	private ReviewServiceImpl reviewService;

	private final User author = user(2, Role.CLIENT);
	private final Game game = game(1, "Catan", "30", 1);
	private Review review;

	@BeforeEach
	void setUp() {
		review = new Review(author, game, 3, "Bien");
		review.setId(7L);
	}

	private void givenGameAndUser() {
		when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
		when(userRepository.findById(2L)).thenReturn(Optional.of(author));
	}

	@Test
	void createRequiresAPurchase() {
		givenGameAndUser();
		when(purchaseRepository.hasPurchased(2L, 1L)).thenReturn(false);

		assertThatThrownBy(() -> reviewService.create(2L, 1L, new ReviewRequest(5, null)))
				.isInstanceOf(BusinessRuleException.class);
		verify(reviewRepository, never()).save(any());
	}

	@Test
	void createRejectsSecondReview() {
		givenGameAndUser();
		when(purchaseRepository.hasPurchased(2L, 1L)).thenReturn(true);
		when(reviewRepository.existsByUserIdAndGameId(2L, 1L)).thenReturn(true);

		assertThatThrownBy(() -> reviewService.create(2L, 1L, new ReviewRequest(5, null)))
				.isInstanceOf(ConflictException.class);
	}

	@Test
	void createSavesVerifiedReview() {
		givenGameAndUser();
		when(purchaseRepository.hasPurchased(2L, 1L)).thenReturn(true);
		when(reviewRepository.existsByUserIdAndGameId(2L, 1L)).thenReturn(false);
		when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

		assertThat(reviewService.create(2L, 1L, new ReviewRequest(5, "Top")))
				.extracting("rating", "comment", "authorName")
				.containsExactly(5, "Top", "Prénom2 N.");
	}

	@Test
	void onlyAuthorCanUpdate() {
		when(reviewRepository.findById(7L)).thenReturn(Optional.of(review));

		assertThatThrownBy(() -> reviewService.update(7L, 3L, new ReviewRequest(1, null)))
				.isInstanceOf(ForbiddenOperationException.class);
		assertThat(reviewService.update(7L, 2L, new ReviewRequest(4, "Mieux")).rating()).isEqualTo(4);
	}

	@Test
	void adminCanDeleteAnyReviewButOtherClientCannot() {
		when(reviewRepository.findById(7L)).thenReturn(Optional.of(review));

		assertThatThrownBy(() -> reviewService.delete(7L, 3L, false)).isInstanceOf(ForbiddenOperationException.class);
		reviewService.delete(7L, 1L, true);
		verify(reviewRepository).delete(review);
	}

	@Test
	void findByGameFailsForUnknownGame() {
		when(gameRepository.existsById(9L)).thenReturn(false);
		assertThatThrownBy(() -> reviewService.findByGame(9L, null)).isInstanceOf(ResourceNotFoundException.class);
	}
}
