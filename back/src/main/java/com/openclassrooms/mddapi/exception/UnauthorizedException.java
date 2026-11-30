package com.openclassrooms.mddapi.exception;

/**
 * Authentification échouée / absente → HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

	public UnauthorizedException(String message) {
		super(message);
	}
}
