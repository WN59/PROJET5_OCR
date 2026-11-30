package com.openclassrooms.mddapi.exception;

/**
 * Conflit métier (ex. e-mail / username déjà pris) → HTTP 409.
 */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}
