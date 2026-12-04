package com.openclassrooms.mddapi.security;

import tools.jackson.databind.ObjectMapper;
import com.openclassrooms.mddapi.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/**
 * Réponse JSON 401 homogène quand un endpoint protégé est appelé sans JWT valide.
 */
@Component
public class JsonAuthEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;

	/** Injection des dépendances par constructeur. */
	public JsonAuthEntryPoint(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/**
	 * Écrit une réponse 401 au format {@link ErrorResponse} (code {@code UNAUTHORIZED}).
	 */
	@Override
	public void commence(
			HttpServletRequest request,
			HttpServletResponse response,
			AuthenticationException authException
	) throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(
				response.getOutputStream(),
				ErrorResponse.builder()
						.timestamp(Instant.now())
						.status(HttpStatus.UNAUTHORIZED.value())
						.code("UNAUTHORIZED")
						.message("Authentification requise.")
						.path(request.getRequestURI())
						.build()
		);
	}
}
