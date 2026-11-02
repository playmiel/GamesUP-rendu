package com.gamesup.purchase.dto;

import com.gamesup.purchase.PurchaseLine;
import java.math.BigDecimal;

public record PurchaseLineResponse(Long gameId, String gameName, int quantity, BigDecimal unitPrice,
		BigDecimal subtotal) {

	public static PurchaseLineResponse from(PurchaseLine line) {
		return new PurchaseLineResponse(line.getGame().getId(), line.getGame().getName(), line.getQuantity(),
				line.getUnitPrice(), line.getSubtotal());
	}
}
