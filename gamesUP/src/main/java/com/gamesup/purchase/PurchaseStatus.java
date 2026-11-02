package com.gamesup.purchase;

import java.util.Set;

/** Remplace les booléens paid / delivered du code d'origine par un cycle de vie explicite. */
public enum PurchaseStatus {
	PENDING,
	PAID,
	DELIVERED,
	CANCELLED;

	public boolean canTransitionTo(PurchaseStatus target) {
		return switch (this) {
			case PENDING -> Set.of(PAID, CANCELLED).contains(target);
			case PAID -> Set.of(DELIVERED, CANCELLED).contains(target);
			case DELIVERED, CANCELLED -> false;
		};
	}
}
