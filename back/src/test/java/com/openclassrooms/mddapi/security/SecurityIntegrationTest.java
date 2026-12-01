package com.openclassrooms.mddapi.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Chaîne de sécurité complète (filtre JWT, règles d'accès, réponses JSON 401) sur l'application réelle,
 * base H2 peuplée par le jeu de démonstration.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void topicsArePublic() throws Exception {
		mockMvc.perform(get("/api/topics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(6));
	}

	@Test
	void protectedRouteWithoutTokenReturnsJson401() throws Exception {
		mockMvc.perform(get("/api/posts/feed"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
				.andExpect(jsonPath("$.path").value("/api/posts/feed"));
	}

	@Test
	void protectedRouteWithInvalidTokenReturns401() throws Exception {
		mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer forged.token.value"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginThenAccessProfileWithToken() throws Exception {
		String body = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"login\":\"alice@mdd.local\",\"password\":\"Password1!\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		String token = JsonPath.read(body, "$.token");

		mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"))
				.andExpect(jsonPath("$.subscriptions").isArray());
	}

	@Test
	void loginWithWrongPasswordReturns401() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"login\":\"alice\",\"password\":\"Wrong1!xx\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Identifiants invalides."));
	}
}
