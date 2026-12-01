package com.openclassrooms.mddapi.exception;

/**
 * Ressource absente → traduite en HTTP 404 par {@link GlobalExceptionHandler}.
 * <p>
 * Exemple d'usage dans un service :
 * {@code throw ResourceNotFoundException.of("Topic", id);}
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

	/**
	 * Fabrique un message standard {@code "<resource> introuvable (id=...)"}.
	 *
	 * @param resource nom métier (Topic, User, Post…)
	 * @param id       identifiant recherché
	 * @return l'exception prête à être levée
	 */
	public static ResourceNotFoundException of(String resource, Object id) {
		return new ResourceNotFoundException(resource + " introuvable (id=" + id + ").");
	}
}
