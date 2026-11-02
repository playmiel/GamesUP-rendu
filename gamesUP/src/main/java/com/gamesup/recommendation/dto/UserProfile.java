package com.gamesup.recommendation.dto;

import java.util.List;

/** Données d'un client transmises au moteur de recommandation. */
public record UserProfile(Long userId, List<RatedGame> purchases, List<Long> wishlist, int limit) {

	/** Jeu acheté ; {@code rating} est null si le client n'a pas laissé d'avis. */
	public record RatedGame(Long gameId, Integer rating) {
	}
}
