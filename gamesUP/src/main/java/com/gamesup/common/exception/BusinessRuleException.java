package com.gamesup.common.exception;

/** Requête valide syntaxiquement mais refusée par une règle métier (stock, statut…) : HTTP 422. */
public class BusinessRuleException extends RuntimeException {

	public BusinessRuleException(String message) {
		super(message);
	}
}
