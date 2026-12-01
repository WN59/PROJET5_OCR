package com.openclassrooms.mddapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Profil utilisateur exposé à l'API (sans mot de passe).
 */
@Getter
@AllArgsConstructor
@Builder
public class UserProfileDto {

	private final Long id;
	private final String email;
	private final String username;
	/** Abonnements (minimal pour la page profil). */
	private final List<TopicDto> subscriptions;
}
