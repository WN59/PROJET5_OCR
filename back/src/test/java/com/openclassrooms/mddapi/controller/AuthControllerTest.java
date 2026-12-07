package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.request.LoginRequest;
import com.openclassrooms.mddapi.dto.request.RegisterRequest;
import com.openclassrooms.mddapi.dto.request.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.response.AuthResponse;
import com.openclassrooms.mddapi.dto.response.UserProfileResponse;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.GlobalExceptionHandler;
import com.openclassrooms.mddapi.exception.UnauthorizedException;
import com.openclassrooms.mddapi.security.JsonAuthEntryPoint;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.security.MddUserDetailsService;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tranche web Auth : HTTP → {@link AuthController} (service mocké, vraie configuration de sécurité).
 */
@WebMvcTest(AuthController.class)
// Vraie configuration de sécurité, filtres actifs : with(user(ALICE)) authentifie la requête
// et @AuthenticationPrincipal transmet cet utilisateur au contrôleur.
@Import({SecurityConfig.class, JsonAuthEntryPoint.class, GlobalExceptionHandler.class})
class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	// Dépendances de la vraie SecurityConfig (le filtre JWT n'intervient pas : pas d'en-tête Authorization).
	@MockitoBean
	private JwtService jwtService;

	@MockitoBean
	private MddUserDetailsService userDetailsService;

	/** Utilisateur connecté simulé (id 1), transmis au contrôleur par {@code @AuthenticationPrincipal}. */
	private static final MddUserDetails ALICE = new MddUserDetails(
			User.builder().id(1L).username("alice").email("alice@mdd.local").passwordHash("hash").build());

	@MockitoBean
	private AuthService authService;

	@Test
	void register_returnsCreatedWithToken() throws Exception {
		when(authService.register(any(RegisterRequest.class))).thenReturn(
				AuthResponse.builder()
						.token("jwt-token")
						.user(UserProfileResponse.builder()
								.id(1L)
								.email("new@mdd.local")
								.username("newbie")
								.subscriptions(List.of())
								.build())
						.build()
		);

		String body = """
				{"email":"new@mdd.local","username":"newbie","password":"Password1!"}
				""";

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.token").value("jwt-token"))
				.andExpect(jsonPath("$.user.username").value("newbie"));
	}

	@Test
	void login_withBadCredentials_returnsUnauthorized() throws Exception {
		when(authService.login(any(LoginRequest.class)))
				.thenThrow(new UnauthorizedException("Identifiants invalides."));

		String body = """
				{"login":"alice","password":"wrong"}
				""";

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void register_withWeakPassword_returnsValidationError() throws Exception {
		String body = """
				{"email":"new@mdd.local","username":"newbie","password":"weak"}
				""";

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
	}

	@Test
	void me_withAuth_returnsProfile() throws Exception {
		when(authService.me(1L)).thenReturn(
				UserProfileResponse.builder()
						.id(1L)
						.email("alice@mdd.local")
						.username("alice")
						.subscriptions(List.of())
						.build()
		);

		mockMvc.perform(get("/api/auth/me").with(user(ALICE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"))
				.andExpect(jsonPath("$.email").value("alice@mdd.local"));
	}

	@Test
	void updateProfile_returnsRefreshedToken() throws Exception {
		when(authService.updateProfile(eq(1L), any(UpdateProfileRequest.class))).thenReturn(
				AuthResponse.builder()
						.token("new-jwt")
						.user(UserProfileResponse.builder()
								.id(1L)
								.email("alice2@mdd.local")
								.username("alice2")
								.subscriptions(List.of())
								.build())
						.build()
		);

		String body = """
				{"email":"alice2@mdd.local","username":"alice2","password":""}
				""";

		mockMvc.perform(put("/api/auth/me")
						.with(user(ALICE))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("new-jwt"))
				.andExpect(jsonPath("$.user.username").value("alice2"));
	}
	@Test
	void updateProfile_withWeakPassword_returnsValidationError() throws Exception {
		String body = """
				{"email":"alice@mdd.local","username":"alice","password":"weak"}
				""";

		mockMvc.perform(put("/api/auth/me")
						.with(user(ALICE))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.errors[0].field").value("password"));
	}

	@Test
	void login_withMalformedJson_returnsGenericBadRequest() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{not json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.message").value("Requête incorrecte."));
	}

	/** Un caractère accentué est refusé : seul l'ASCII garantit qu'un caractère vaut un octet pour BCrypt. */
	@Test
	void passwordWithAccentIsRejected() throws Exception {
		String password = "Motdepassé1!";

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"new@mdd.local\",\"username\":\"newbie\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("password"));
		mockMvc.perform(put("/api/auth/me")
						.with(user(ALICE))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"new@mdd.local\",\"username\":\"newbie\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("password"));
	}
}
