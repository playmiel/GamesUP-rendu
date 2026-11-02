package com.gamesup.purchase;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ForbiddenOperationException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.inventory.Inventory;
import com.gamesup.purchase.dto.PurchaseLineRequest;
import com.gamesup.purchase.dto.PurchaseRequest;
import com.gamesup.purchase.dto.PurchaseResponse;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseServiceImpl implements PurchaseService {

	private final PurchaseRepository purchaseRepository;
	private final GameRepository gameRepository;
	private final UserRepository userRepository;

	@Override
	public PurchaseResponse create(Long userId, PurchaseRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

		// Regroupe les lignes portant sur le même jeu
		Map<Long, Integer> quantities = request.lines().stream()
				.collect(Collectors.toMap(PurchaseLineRequest::gameId, PurchaseLineRequest::quantity,
						Integer::sum, LinkedHashMap::new));
		Map<Long, Game> games = gameRepository.findAllById(quantities.keySet()).stream()
				.collect(Collectors.toMap(Game::getId, Function.identity()));

		Purchase purchase = new Purchase(user);
		quantities.forEach((gameId, quantity) -> {
			Game game = games.get(gameId);
			if (game == null) {
				throw new ResourceNotFoundException("Jeu", gameId);
			}
			Inventory inventory = game.getInventory();
			if (inventory == null || !inventory.canSupply(quantity)) {
				throw new BusinessRuleException("Stock insuffisant pour « %s » (disponible : %d)"
						.formatted(game.getName(), game.getStockQuantity()));
			}
			inventory.decrease(quantity);
			purchase.addLine(new PurchaseLine(game, quantity, game.getPrice()));
		});
		return PurchaseResponse.from(purchaseRepository.save(purchase));
	}

	@Override
	@Transactional(readOnly = true)
	public Page<PurchaseResponse> findByUser(Long userId, Pageable pageable) {
		return purchaseRepository.findByUserId(userId, pageable).map(PurchaseResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<PurchaseResponse> findAll(Pageable pageable) {
		return purchaseRepository.findAll(pageable).map(PurchaseResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public PurchaseResponse findById(Long id, Long requesterId, boolean requesterIsAdmin) {
		Purchase purchase = getEntity(id);
		checkAccess(purchase, requesterId, requesterIsAdmin);
		return PurchaseResponse.from(purchase);
	}

	@Override
	public PurchaseResponse cancel(Long id, Long requesterId, boolean requesterIsAdmin) {
		Purchase purchase = getEntity(id);
		checkAccess(purchase, requesterId, requesterIsAdmin);
		if (!requesterIsAdmin && purchase.getStatus() != PurchaseStatus.PENDING) {
			throw new BusinessRuleException("Seule une commande en attente de paiement peut être annulée");
		}
		changeStatus(purchase, PurchaseStatus.CANCELLED);
		return PurchaseResponse.from(purchase);
	}

	@Override
	public PurchaseResponse updateStatus(Long id, PurchaseStatus status) {
		Purchase purchase = getEntity(id);
		changeStatus(purchase, status);
		return PurchaseResponse.from(purchase);
	}

	@Override
	public PurchaseResponse archive(Long id) {
		Purchase purchase = getEntity(id);
		if (purchase.getStatus() != PurchaseStatus.DELIVERED && purchase.getStatus() != PurchaseStatus.CANCELLED) {
			throw new BusinessRuleException("Seule une commande livrée ou annulée peut être archivée");
		}
		purchase.setArchived(true);
		return PurchaseResponse.from(purchase);
	}

	private void changeStatus(Purchase purchase, PurchaseStatus target) {
		if (!purchase.getStatus().canTransitionTo(target)) {
			throw new BusinessRuleException("Transition de statut impossible : %s → %s"
					.formatted(purchase.getStatus(), target));
		}
		if (target == PurchaseStatus.CANCELLED) {
			// remise en stock des articles
			purchase.getLines().forEach(line -> line.getGame().getInventory().increase(line.getQuantity()));
		}
		purchase.setStatus(target);
	}

	private static void checkAccess(Purchase purchase, Long requesterId, boolean requesterIsAdmin) {
		if (!requesterIsAdmin && !purchase.getUser().getId().equals(requesterId)) {
			throw new ForbiddenOperationException("Cette commande ne vous appartient pas");
		}
	}

	private Purchase getEntity(Long id) {
		return purchaseRepository.findWithLinesById(id).orElseThrow(() -> new ResourceNotFoundException("Commande", id));
	}
}
