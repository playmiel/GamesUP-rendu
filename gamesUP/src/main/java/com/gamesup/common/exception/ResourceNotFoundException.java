package com.gamesup.common.exception;

/** Ressource demandée inexistante : traduite en HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String resource, Object id) {
		super("%s introuvable (id = %s)".formatted(resource, id));
	}
}
