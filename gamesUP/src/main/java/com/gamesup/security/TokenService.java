package com.gamesup.security;

import com.gamesup.user.User;

/** Émission des jetons d'accès (abstraction : l'implémentation JWT peut être remplacée). */
public interface TokenService {

	IssuedToken issue(User user);

	record IssuedToken(String value, long expiresInSeconds) {
	}
}
