package com.gamesup.common.exception;

/** Conflit avec l'état actuel des données (doublon, ressource encore référencée) : HTTP 409. */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}
