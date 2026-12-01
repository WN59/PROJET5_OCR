package com.openclassrooms.mddapi.exception;

/**
 * Conflit métier (ex. e-mail / username déjà pris) → HTTP 409.
 */
public class ConflictException extends RuntimeException {

	/**
	 * Crée l'exception avec le message affiché à l'utilisateur.
	 *
	 * @param message message renvoyé tel quel dans la réponse JSON
	 */
	public ConflictException(String message) {
		super(message);
	}
}
