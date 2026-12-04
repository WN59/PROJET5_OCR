package com.openclassrooms.mddapi.exception;

/**
 * Ressource absente (article, thème, utilisateur...) : traduite en HTTP 404 par {@link GlobalExceptionHandler}.
 * <p>
 * Exemple dans un service : {@code throw new ResourceNotFoundException("Article introuvable.");}
 * </p>
 */
public class ResourceNotFoundException extends RuntimeException {

	/**
	 * Crée l'exception avec le message affiché à l'utilisateur.
	 *
	 * @param message message renvoyé tel quel dans la réponse JSON
	 */
	public ResourceNotFoundException(String message) {
		super(message);
	}
}
