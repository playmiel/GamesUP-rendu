package com.gamesup.security;

/**
 * Utilisateur authentifié, injecté directement en paramètre des contrôleurs
 * (voir {@link CurrentUserArgumentResolver}) : les services restent indépendants de Spring Security.
 */
public record CurrentUser(Long id, boolean admin) {
}
