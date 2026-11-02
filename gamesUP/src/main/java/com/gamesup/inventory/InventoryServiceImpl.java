package com.gamesup.inventory;

import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.inventory.dto.InventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

	private final InventoryRepository inventoryRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<InventoryResponse> findAll(Pageable pageable) {
		return inventoryRepository.findAll(pageable).map(InventoryResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public InventoryResponse findByGameId(Long gameId) {
		return InventoryResponse.from(getByGameId(gameId));
	}

	@Override
	public InventoryResponse updateStock(Long gameId, int quantity) {
		Inventory inventory = getByGameId(gameId);
		inventory.setQuantity(quantity);
		return InventoryResponse.from(inventory);
	}

	private Inventory getByGameId(Long gameId) {
		return inventoryRepository.findByGameId(gameId)
				.orElseThrow(() -> new ResourceNotFoundException("Stock du jeu", gameId));
	}
}
