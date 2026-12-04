package com.openclassrooms.mddapi.exception;

import com.openclassrooms.mddapi.dto.response.ErrorResponse.FieldErrorItem;
import com.openclassrooms.mddapi.dto.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Point unique de traduction des exceptions en réponses HTTP JSON.
 * <p>
 * Utilisation côté métier : {@code throw new ResourceNotFoundException("Thème introuvable.");}
 * → le client reçoit un {@link ErrorResponse} avec {@code status=404}.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/**
	 * Ressource absente → 404.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), request, null);
	}

	/**
	 * Auth échouée → 401.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex, WebRequest request) {
		return build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request, null);
	}

	/**
	 * Conflit métier (doublon e-mail / username) → 409.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ErrorResponse> handleBusinessConflict(ConflictException ex, WebRequest request) {
		return build(HttpStatus.CONFLICT, "CONFLICT", ex.getMessage(), request, null);
	}

	/**
	 * Échec {@code @Valid} sur le body → 400 + détail par champ.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		List<FieldErrorItem> errors = ex.getBindingResult().getFieldErrors().stream()
				.map(this::toFieldError)
				.collect(Collectors.toList());
		return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
				"La requête contient des données invalides.", request, errors);
	}

	/**
	 * Contraintes Bean Validation hors body (path/query) → 400.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleConstraint(ConstraintViolationException ex, WebRequest request) {
		List<FieldErrorItem> errors = ex.getConstraintViolations().stream()
				.map(v -> FieldErrorItem.builder()
						.field(v.getPropertyPath().toString())
						.message(v.getMessage())
						.build())
				.collect(Collectors.toList());
		return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
				"La requête contient des données invalides.", request, errors);
	}

	/**
	 * Paramètre manquant, type incorrect, JSON illisible → 400.
	 * Message générique : le message technique (types Java, détails Jackson) reste dans les logs.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler({
			MissingServletRequestParameterException.class,
			MethodArgumentTypeMismatchException.class,
			HttpMessageNotReadableException.class
	})
	public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex, WebRequest request) {
		log.debug("Requête incorrecte : {}", ex.getMessage());
		return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Requête incorrecte.", request, null);
	}

	/**
	 * Mauvaise méthode HTTP (ex. POST sur une ressource GET-only) → 405.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
			HttpRequestMethodNotSupportedException ex, WebRequest request) {
		return build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
				"Méthode HTTP non supportée pour cette ressource.", request, null);
	}

	/**
	 * URL inconnue → 404.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleUnknownUrl(NoResourceFoundException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "Cette adresse n'existe pas.", request, null);
	}

	/**
	 * Corps envoyé dans un format non géré (ex. {@code text/plain} au lieu de JSON) → 415.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
			HttpMediaTypeNotSupportedException ex, WebRequest request) {
		return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE",
				"Format de contenu non supporté : envoyez du JSON.", request, null);
	}

	/**
	 * Violation unique / FK → 409.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleConflict(DataIntegrityViolationException ex, WebRequest request) {
		log.warn("Conflit d'intégrité données", ex);
		return build(HttpStatus.CONFLICT, "CONFLICT",
				"Conflit avec une donnée existante (contrainte unique / FK).", request, null);
	}

	/**
	 * MySQL injoignable ou erreur d'accès données → 503.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException ex, WebRequest request) {
		log.error("Erreur d'accès base de données", ex);
		return build(HttpStatus.SERVICE_UNAVAILABLE, "DB_ERROR",
				"Impossible d'accéder à la base de données.", request, null);
	}

	/**
	 * Filet de sécurité pour toute autre exception → 500.
	 *
	 * @param ex exception interceptée
	 * @param request requête en cours (pour le chemin renvoyé)
	 * @return la réponse d'erreur JSON
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request) {
		log.error("Erreur inattendue: {} - {}", ex.getClass().getName(), ex.getMessage(), ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
				"Une erreur interne est survenue.", request, null);
	}

	/** Convertit une erreur de validation Spring en élément de la réponse JSON. */
	private FieldErrorItem toFieldError(FieldError error) {
		return FieldErrorItem.builder()
				.field(error.getField())
				.message(error.getDefaultMessage())
				.build();
	}

	/** Construit la réponse d'erreur homogène (horodatage, statut, code, message, chemin, détails). */
	private ResponseEntity<ErrorResponse> build(
			HttpStatus status,
			String code,
			String message,
			WebRequest request,
			List<FieldErrorItem> errors
	) {
		String path = request.getDescription(false).replace("uri=", "");
		ErrorResponse body = ErrorResponse.builder()
				.timestamp(Instant.now())
				.status(status.value())
				.code(code)
				.message(message)
				.path(path)
				.errors(errors)
				.build();
		return ResponseEntity.status(status).body(body);
	}
}
