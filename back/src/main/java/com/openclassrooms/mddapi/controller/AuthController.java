package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.request.LoginRequest;
import com.openclassrooms.mddapi.dto.request.RegisterRequest;
import com.openclassrooms.mddapi.dto.request.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.response.AuthResponse;
import com.openclassrooms.mddapi.dto.response.UserProfileResponse;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints d'authentification et de profil ({@code /api/auth}).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	/** Injection des dépendances par constructeur. */
	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	/**
	 * Inscription.
	 *
	 * @param request e-mail, nom d'utilisateur et mot de passe
	 * @return {@code 201} avec le JWT et le profil ; {@code 400} si les données sont invalides ;
	 *         {@code 409} si l'e-mail ou le nom est déjà utilisé
	 */
	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
	}

	/**
	 * Connexion par e-mail ou nom d'utilisateur.
	 *
	 * @param request identifiant et mot de passe
	 * @return {@code 200} avec le JWT et le profil ; {@code 401} si les identifiants sont incorrects
	 */
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	/**
	 * Profil de l'utilisateur connecté, avec ses abonnements.
	 *
	 * @param currentUser utilisateur connecté, fourni par Spring Security à partir du JWT
	 * @return {@code 200} avec le profil
	 */
	@GetMapping("/me")
	public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal MddUserDetails currentUser) {
		return ResponseEntity.ok(authService.me(currentUser.getId()));
	}

	/**
	 * Mise à jour du profil (nom, e-mail, mot de passe optionnel).
	 *
	 * @param currentUser utilisateur connecté, fourni par Spring Security à partir du JWT
	 * @param request nouvelles valeurs
	 * @return {@code 200} avec un JWT rafraîchi ; {@code 400} si les données sont invalides ;
	 *         {@code 409} si l'e-mail ou le nom est pris par un autre compte
	 */
	@PutMapping("/me")
	public ResponseEntity<AuthResponse> updateProfile(
			@AuthenticationPrincipal MddUserDetails currentUser,
			@Valid @RequestBody UpdateProfileRequest request
	) {
		return ResponseEntity.ok(authService.updateProfile(currentUser.getId(), request));
	}
}
