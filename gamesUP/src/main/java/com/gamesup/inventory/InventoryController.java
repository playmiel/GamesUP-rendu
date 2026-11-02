package com.gamesup.inventory;

import com.gamesup.inventory.dto.InventoryResponse;
import com.gamesup.inventory.dto.StockUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

	private final InventoryService inventoryService;

	@GetMapping
	public Page<InventoryResponse> findAll(@ParameterObject @PageableDefault(size = 50) Pageable pageable) {
		return inventoryService.findAll(pageable);
	}

	@GetMapping("/{gameId}")
	public InventoryResponse findByGameId(@PathVariable Long gameId) {
		return inventoryService.findByGameId(gameId);
	}

	@PutMapping("/{gameId}")
	public InventoryResponse updateStock(@PathVariable Long gameId, @Valid @RequestBody StockUpdateRequest request) {
		return inventoryService.updateStock(gameId, request.quantity());
	}
}
