package com.openclassrooms.mddapi.exception;

/**
 * Authentification échouée / absente → HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

	/**
	 * Crée l'exception avec le message affiché à l'utilisateur.
	 *
	 * @param message message renvoyé tel quel dans la réponse JSON
	 */
	public UnauthorizedException(String message) {
		super(message);
	}
}
