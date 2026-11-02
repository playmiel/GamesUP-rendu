package com.gamesup.purchase.dto;

import com.gamesup.purchase.Purchase;
import com.gamesup.purchase.PurchaseStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseResponse(Long id, Long userId, String customerEmail, LocalDateTime createdAt,
		PurchaseStatus status, boolean archived, List<PurchaseLineResponse> lines, BigDecimal total) {

	public static PurchaseResponse from(Purchase purchase) {
		return new PurchaseResponse(
				purchase.getId(),
				purchase.getUser().getId(),
				purchase.getUser().getEmail(),
				purchase.getCreatedAt(),
				purchase.getStatus(),
				purchase.isArchived(),
				purchase.getLines().stream().map(PurchaseLineResponse::from).toList(),
				purchase.getTotal());
	}
}
