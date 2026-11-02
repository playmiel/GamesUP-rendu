package com.gamesup.purchase;

import static com.gamesup.support.TestData.game;
import static com.gamesup.support.TestData.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ForbiddenOperationException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.purchase.dto.PurchaseLineRequest;
import com.gamesup.purchase.dto.PurchaseRequest;
import com.gamesup.purchase.dto.PurchaseResponse;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceImplTest {

	@Mock
	private PurchaseRepository purchaseRepository;
	@Mock
	private GameRepository gameRepository;
	@Mock
	private UserRepository userRepository;
	@InjectMocks
	private PurchaseServiceImpl purchaseService;

	private final User client = user(2, Role.CLIENT);

	private Purchase purchaseOf(User owner, PurchaseStatus status, Game game, int quantity) {
		Purchase purchase = new Purchase(owner);
		purchase.setId(50L);
		purchase.setStatus(status);
		purchase.addLine(new PurchaseLine(game, quantity, game.getPrice()));
		return purchase;
	}

	@Test
	void createMergesLinesDecrementsStockAndFreezesPrice() {
		Game catan = game(1, "Catan", "30.00", 5);
		when(userRepository.findById(2L)).thenReturn(Optional.of(client));
		when(gameRepository.findAllById(Set.of(1L))).thenReturn(List.of(catan));
		when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

		PurchaseResponse response = purchaseService.create(2L, new PurchaseRequest(List.of(
				new PurchaseLineRequest(1L, 1), new PurchaseLineRequest(1L, 2))));

		assertThat(response.lines()).singleElement().satisfies(line -> {
			assertThat(line.quantity()).isEqualTo(3);
			assertThat(line.unitPrice()).isEqualByComparingTo("30.00");
		});
		assertThat(response.total()).isEqualByComparingTo("90.00");
		assertThat(response.status()).isEqualTo(PurchaseStatus.PENDING);
		assertThat(catan.getStockQuantity()).isEqualTo(2);
	}

	@Test
	void createRejectsInsufficientStock() {
		Game hanabi = game(3, "Hanabi", "9.90", 1);
		when(userRepository.findById(2L)).thenReturn(Optional.of(client));
		when(gameRepository.findAllById(Set.of(3L))).thenReturn(List.of(hanabi));

		assertThatThrownBy(() -> purchaseService.create(2L, new PurchaseRequest(List.of(new PurchaseLineRequest(3L, 2)))))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("Stock insuffisant");
		assertThat(hanabi.getStockQuantity()).isEqualTo(1);
		verify(purchaseRepository, never()).save(any());
	}

	@Test
	void createRejectsUnknownGame() {
		when(userRepository.findById(2L)).thenReturn(Optional.of(client));
		when(gameRepository.findAllById(Set.of(9L))).thenReturn(List.of());

		assertThatThrownBy(() -> purchaseService.create(2L, new PurchaseRequest(List.of(new PurchaseLineRequest(9L, 1)))))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void clientCanCancelPendingPurchaseAndStockIsRestored() {
		Game catan = game(1, "Catan", "30.00", 0);
		when(purchaseRepository.findWithLinesById(50L))
				.thenReturn(Optional.of(purchaseOf(client, PurchaseStatus.PENDING, catan, 2)));

		PurchaseResponse response = purchaseService.cancel(50L, 2L, false);

		assertThat(response.status()).isEqualTo(PurchaseStatus.CANCELLED);
		assertThat(catan.getStockQuantity()).isEqualTo(2);
	}

	@Test
	void clientCannotCancelPaidPurchase() {
		when(purchaseRepository.findWithLinesById(50L))
				.thenReturn(Optional.of(purchaseOf(client, PurchaseStatus.PAID, game(1, "Catan", "30", 0), 1)));

		assertThatThrownBy(() -> purchaseService.cancel(50L, 2L, false)).isInstanceOf(BusinessRuleException.class);
	}

	@Test
	void otherClientCannotReadPurchase() {
		when(purchaseRepository.findWithLinesById(50L))
				.thenReturn(Optional.of(purchaseOf(client, PurchaseStatus.PENDING, game(1, "Catan", "30", 0), 1)));

		assertThatThrownBy(() -> purchaseService.findById(50L, 99L, false))
				.isInstanceOf(ForbiddenOperationException.class);
		assertThat(purchaseService.findById(50L, 99L, true).id()).isEqualTo(50L);
	}

	@Test
	void updateStatusRejectsInvalidTransition() {
		when(purchaseRepository.findWithLinesById(50L))
				.thenReturn(Optional.of(purchaseOf(client, PurchaseStatus.PENDING, game(1, "Catan", "30", 0), 1)));

		assertThatThrownBy(() -> purchaseService.updateStatus(50L, PurchaseStatus.DELIVERED))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("PENDING");
	}

	@Test
	void archiveOnlyFinishedPurchases() {
		Purchase delivered = purchaseOf(client, PurchaseStatus.DELIVERED, game(1, "Catan", "30", 0), 1);
		Purchase pending = purchaseOf(client, PurchaseStatus.PENDING, game(1, "Catan", "30", 0), 1);
		pending.setId(51L);
		when(purchaseRepository.findWithLinesById(50L)).thenReturn(Optional.of(delivered));
		when(purchaseRepository.findWithLinesById(51L)).thenReturn(Optional.of(pending));

		assertThat(purchaseService.archive(50L).archived()).isTrue();
		assertThatThrownBy(() -> purchaseService.archive(51L)).isInstanceOf(BusinessRuleException.class);
	}
}
