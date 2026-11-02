package com.gamesup.inventory.dto;

import com.gamesup.inventory.Inventory;

public record InventoryResponse(Long gameId, String gameName, int quantity) {

	public static InventoryResponse from(Inventory inventory) {
		return new InventoryResponse(inventory.getGame().getId(), inventory.getGame().getName(), inventory.getQuantity());
	}
}
