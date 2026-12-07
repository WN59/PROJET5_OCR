package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.UnauthorizedException;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Utilisateur connecté, lu depuis l'authentification construite par le filtre JWT.
 * Seul endroit où les services obtiennent l'utilisateur courant (une responsabilité, pas de copie).
 */
@Service
public class CurrentUserService {

	private final UserRepository userRepository;

	/** Injection des dépendances par constructeur. */
	public CurrentUserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/**
	 * Renvoie l'utilisateur porté par le jeton, sans accès à la base.
	 * Suffit pour lire ses champs (identifiant, e-mail, nom).
	 *
	 * @param authentication authentification fournie par Spring Security, éventuellement {@code null}
	 * @return l'utilisateur chargé par le filtre JWT (détaché de la transaction courante)
	 * @throws UnauthorizedException si la requête n'est pas authentifiée par un JWT
	 */
	public User fromToken(Authentication authentication) {
		if (authentication == null || !(authentication.getPrincipal() instanceof MddUserDetails details)) {
			throw new UnauthorizedException("Authentification requise.");
		}
		return details.getUser();
	}

	/**
	 * Recharge l'utilisateur connecté depuis la base, pour le modifier ou le relier à une autre
	 * entité dans la transaction courante.
	 *
	 * @param authentication authentification fournie par Spring Security
	 * @return l'utilisateur géré par la transaction courante
	 * @throws UnauthorizedException si la requête n'est pas authentifiée ou si le compte n'existe plus
	 */
	public User load(Authentication authentication) {
		Long id = fromToken(authentication).getId();
		return userRepository.findById(id)
				.orElseThrow(() -> new UnauthorizedException("Authentification requise."));
	}
}
