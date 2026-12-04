package com.openclassrooms.mddapi.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Vérifie la traduction de chaque type d'exception en réponse JSON homogène,
 * sans exposer de détail technique.
 */
class GlobalExceptionHandlerTest {

	@RestController
	static class ThrowingController {

		@GetMapping("/boom/{kind}")
		String boom(@PathVariable String kind) {
			throw switch (kind) {
				case "not-found" -> new ResourceNotFoundException("Article introuvable.");
				case "conflict" -> new ConflictException("Déjà pris.");
				case "unauthorized" -> new UnauthorizedException("Identifiants invalides.");
				case "integrity" -> new DataIntegrityViolationException("Duplicate entry 'x' for key 'UK_secret'");
				case "database" -> new QueryTimeoutException("Connection refused: mysql:3306");
				default -> new IllegalStateException("NullPointer in com.openclassrooms.Secret");
			};
		}

		@GetMapping("/typed/{id}")
		String typed(@PathVariable Long id) {
			return "ok";
		}

		@PostMapping(path = "/json", consumes = MediaType.APPLICATION_JSON_VALUE)
		String json(@RequestBody String body) {
			return "ok";
		}
	}

	private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();

	@Test
	void notFoundBecomes404() throws Exception {
		mockMvc.perform(get("/boom/not-found"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"))
				.andExpect(jsonPath("$.message").value("Article introuvable."))
				.andExpect(jsonPath("$.path").value("/boom/not-found"));
	}

	@Test
	void businessConflictBecomes409() throws Exception {
		mockMvc.perform(get("/boom/conflict"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Déjà pris."));
	}

	@Test
	void unauthorizedBecomes401() throws Exception {
		mockMvc.perform(get("/boom/unauthorized"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void integrityViolationHidesDatabaseDetails() throws Exception {
		mockMvc.perform(get("/boom/integrity"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Conflit avec une donnée existante (contrainte unique / FK)."));
	}

	@Test
	void databaseFailureBecomes503() throws Exception {
		mockMvc.perform(get("/boom/database"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.code").value("DB_ERROR"));
	}

	@Test
	void unexpectedErrorBecomesGeneric500() throws Exception {
		mockMvc.perform(get("/boom/other"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.message").value("Une erreur interne est survenue."));
	}

	@Test
	void wrongParameterTypeBecomesGeneric400() throws Exception {
		mockMvc.perform(get("/typed/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.message").value("Requête incorrecte."));
	}

	@Test
	void wrongHttpMethodBecomes405() throws Exception {
		mockMvc.perform(post("/typed/1"))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
	}

	@Test
	void wrongContentTypeBecomes415() throws Exception {
		mockMvc.perform(post("/json").contentType(MediaType.TEXT_PLAIN).content("x"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
	}
}
