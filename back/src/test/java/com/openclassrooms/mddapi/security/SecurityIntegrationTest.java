package com.openclassrooms.mddapi.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Chaîne de sécurité complète (filtre JWT, règles d'accès, réponses JSON 401) sur l'application réelle,
 * base H2 peuplée par le script de démonstration {@code database/02-data.sql}.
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
		String token = loginAsAlice();

		mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"))
				.andExpect(jsonPath("$.subscriptions").isArray());
	}

	@Test
	void feedWithTokenContainsOnlyFollowedTopics() throws Exception {
		// Chaîne complète : JWT -> @AuthenticationPrincipal -> service -> base H2 (alice suit Java, Angular, Sécurité).
		mockMvc.perform(get("/api/posts/feed").header("Authorization", "Bearer " + loginAsAlice()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", not(empty())))
				.andExpect(jsonPath("$[*].topicName", everyItem(oneOf("Java", "Angular", "Sécurité"))));
	}

	@Test
	void loginWithWrongPasswordReturns401() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"login\":\"alice\",\"password\":\"Wrong1!xx\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Identifiants invalides."));
	}

	@Test
	void unknownUrlWithTokenReturns404() throws Exception {
		mockMvc.perform(get("/api/unknown").header("Authorization", "Bearer " + loginAsAlice()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"))
				.andExpect(jsonPath("$.path").value("/api/unknown"));
	}

	@Test
	void textBodyReturns415() throws Exception {
		mockMvc.perform(post("/api/auth/login").contentType(MediaType.TEXT_PLAIN).content("x"))
				.andExpect(status().isUnsupportedMediaType());
	}

	/** BCrypt lit 72 octets au maximum : 72 caractères ASCII passent, au-delà la validation refuse. */
	@Test
	void registerAcceptsPasswordUpToBcryptLimit() throws Exception {
		mockMvc.perform(register("limit72", "Aa1!" + "x".repeat(68)))
				.andExpect(status().isCreated());
		mockMvc.perform(register("limit73", "Aa1!" + "x".repeat(69)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("password"));
	}

	@Test
	void loginWithTooLongPasswordReturns401() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"login\":\"alice\",\"password\":\"" + "x".repeat(80) + "\"}"))
				.andExpect(status().isUnauthorized());
	}

	private static MockHttpServletRequestBuilder register(String username, String password) {
		return post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s@mdd.local\",\"username\":\"%s\",\"password\":\"%s\"}"
						.formatted(username, username, password));
	}

	private String loginAsAlice() throws Exception {
		String body = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"login\":\"alice@mdd.local\",\"password\":\"Password1!\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.token");
	}
}
