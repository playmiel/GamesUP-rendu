package com.gamesup.inventory;

import com.gamesup.inventory.dto.InventoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InventoryService {

	Page<InventoryResponse> findAll(Pageable pageable);

	InventoryResponse findByGameId(Long gameId);

	InventoryResponse updateStock(Long gameId, int quantity);
}
