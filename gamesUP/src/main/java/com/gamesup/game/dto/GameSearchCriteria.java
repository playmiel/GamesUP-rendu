package com.gamesup.game.dto;

import java.math.BigDecimal;

/**
 * Critères de recherche du catalogue, tous optionnels et cumulables.
 *
 * @param name        fragment du nom (insensible à la casse)
 * @param players     nombre de joueurs autorisé par le jeu
 * @param age         âge du joueur : jeux dont l'âge minimum est inférieur ou égal
 * @param inStock     uniquement les jeux disponibles
 */
public record GameSearchCriteria(
		String name,
		Long categoryId,
		Long publisherId,
		Long authorId,
		BigDecimal minPrice,
		BigDecimal maxPrice,
		Integer players,
		Integer age,
		Boolean inStock) {
}
