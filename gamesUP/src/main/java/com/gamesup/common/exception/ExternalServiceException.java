package com.gamesup.common.exception;

/** Service externe (API Python de recommandation) indisponible ou en erreur : HTTP 503. */
public class ExternalServiceException extends RuntimeException {

	public ExternalServiceException(String message, Throwable cause) {
		super(message, cause);
	}
}
