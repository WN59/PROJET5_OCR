package com.openclassrooms.mddapi.security;

import com.openclassrooms.mddapi.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Charge les utilisateurs pour Spring Security. Le filtre JWT utilise {@link #loadUserById(Long)},
 * car le sujet du jeton est l'identifiant de l'utilisateur (stable si le nom change).
 */
@Service
public class MddUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	/** Injection des dépendances par constructeur. */
	public MddUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/**
	 * Charge un utilisateur par son nom (contrat {@link UserDetailsService}).
	 *
	 * @param username nom d'utilisateur
	 * @return l'utilisateur adapté pour Spring Security
	 * @throws UsernameNotFoundException si aucun compte ne porte ce nom
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByUsername(username)
				.map(MddUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: " + username));
	}

	/**
	 * Charge un utilisateur par son identifiant (sujet du JWT).
	 *
	 * @param id identifiant de l'utilisateur
	 * @return l'utilisateur adapté pour Spring Security
	 * @throws UsernameNotFoundException si le compte n'existe plus
	 */
	public UserDetails loadUserById(Long id) {
		return userRepository.findById(id)
				.map(MddUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: id=" + id));
	}
}
