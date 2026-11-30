package com.openclassrooms.mddapi.security;

import com.openclassrooms.mddapi.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Charge un utilisateur par nom d’utilisateur (subject Spring Security).
 */
@Service
public class MddUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public MddUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByUsername(username)
				.map(MddUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: " + username));
	}

	public UserDetails loadUserById(Long id) {
		return userRepository.findById(id)
				.map(MddUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: id=" + id));
	}
}
