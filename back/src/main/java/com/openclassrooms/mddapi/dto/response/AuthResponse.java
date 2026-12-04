package com.openclassrooms.mddapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Réponse d'inscription / connexion : JWT + profil.
 */
@Getter
@AllArgsConstructor
@Builder
public class AuthResponse {

	private final String token;
	@Builder.Default
	private final String type = "Bearer";
	private final UserProfileResponse user;
}
