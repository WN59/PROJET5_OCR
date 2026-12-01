package com.openclassrooms.mddapi.security;

import tools.jackson.databind.ObjectMapper;
import com.openclassrooms.mddapi.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/**
 * Réponse JSON 403 homogène (authentifié mais non autorisé).
 * Le MVP n'a qu'un rôle utilisateur : ce cas ne se produit pas encore, le gestionnaire
 * garantit un format d'erreur cohérent si des rôles sont ajoutés.
 */
@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

	private final ObjectMapper objectMapper;

	/** Injection des dépendances par constructeur. */
	public JsonAccessDeniedHandler(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/**
	 * Écrit une réponse 403 au format {@link ErrorResponse} (code {@code FORBIDDEN}).
	 */
	@Override
	public void handle(
			HttpServletRequest request,
			HttpServletResponse response,
			AccessDeniedException accessDeniedException
	) throws IOException {
		response.setStatus(HttpStatus.FORBIDDEN.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(
				response.getOutputStream(),
				ErrorResponse.builder()
						.timestamp(Instant.now())
						.status(HttpStatus.FORBIDDEN.value())
						.code("FORBIDDEN")
						.message("Accès refusé.")
						.path(request.getRequestURI())
						.build()
		);
	}
}
