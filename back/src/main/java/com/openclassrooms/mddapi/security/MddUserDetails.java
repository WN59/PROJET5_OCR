package com.openclassrooms.mddapi.security;

import com.openclassrooms.mddapi.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Adaptateur {@link User} → {@link UserDetails} : représente l'utilisateur connecté dans Spring Security.
 * Tous les comptes ont le rôle {@code ROLE_USER} et sont toujours actifs (pas de verrouillage dans le MVP).
 */
public class MddUserDetails implements UserDetails {

	/** Utilisateur authentifié (champ sérialisable : {@link UserDetails} étend {@code Serializable}). */
	private final User user;

	/**
	 * Enveloppe un utilisateur pour Spring Security.
	 *
	 * @param user utilisateur chargé depuis la base
	 */
	public MddUserDetails(User user) {
		this.user = user;
	}

	/**
	 * Entité utilisateur portée par l'authentification.
	 *
	 * @return l'utilisateur connecté
	 */
	public User getUser() {
		return user;
	}

	/**
	 * Identifiant de l'utilisateur connecté.
	 *
	 * @return l'identifiant
	 */
	public Long getId() {
		return user.getId();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_USER"));
	}

	@Override
	public String getPassword() {
		return user.getPasswordHash();
	}

	@Override
	public String getUsername() {
		return user.getUsername();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
