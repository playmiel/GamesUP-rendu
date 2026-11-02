package com.gamesup.common.exception;

/** L'utilisateur est authentifié mais n'est pas propriétaire de la ressource : HTTP 403. */
public class ForbiddenOperationException extends RuntimeException {

	public ForbiddenOperationException(String message) {
		super(message);
	}
}
