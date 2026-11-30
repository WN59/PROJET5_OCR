package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.AuthResponse;
import com.openclassrooms.mddapi.dto.LoginRequest;
import com.openclassrooms.mddapi.dto.RegisterRequest;
import com.openclassrooms.mddapi.dto.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.UserProfileDto;
import com.openclassrooms.mddapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints d’authentification et de profil ({@code /api/auth}).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	/** Inscription → 201 + JWT. */
	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
	}

	/** Connexion (e-mail ou username) → 200 + JWT. */
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	/** Profil de l’utilisateur connecté. */
	@GetMapping("/me")
	public ResponseEntity<UserProfileDto> me(Authentication authentication) {
		return ResponseEntity.ok(authService.me(authentication));
	}

	/** Mise à jour profil (username, e-mail, mot de passe optionnel) → JWT rafraîchi. */
	@PutMapping("/me")
	public ResponseEntity<AuthResponse> updateProfile(
			Authentication authentication,
			@Valid @RequestBody UpdateProfileRequest request
	) {
		return ResponseEntity.ok(authService.updateProfile(authentication, request));
	}
}
