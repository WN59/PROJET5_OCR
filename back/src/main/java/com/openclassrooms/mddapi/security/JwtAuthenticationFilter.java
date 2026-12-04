package com.openclassrooms.mddapi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre exécuté une fois par requête : lit l'en-tête {@code Authorization: Bearer <jwt>} et,
 * si le jeton est valide, authentifie l'utilisateur dans le {@code SecurityContext}.
 * Sans jeton valide, la requête continue en anonyme : les règles de {@link SecurityConfig}
 * décident ensuite de l'accès (401 sur les routes protégées).
 * Instancié par {@link SecurityConfig} (pas de {@code @Component}) pour ne tourner que dans la chaîne Spring Security.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final MddUserDetailsService userDetailsService;

	/** Injection des dépendances par constructeur. */
	public JwtAuthenticationFilter(JwtService jwtService, MddUserDetailsService userDetailsService) {
		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
	}

	/**
	 * Authentifie la requête si elle porte un JWT valide d'un compte existant, puis passe au filtre suivant.
	 */
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain
	) throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.startsWith("Bearer ")) {
			Long userId = jwtService.extractUserId(header.substring(7));
			if (userId != null) {
				authenticate(userId);
			}
		}
		filterChain.doFilter(request, response);
	}

	/** Place l'utilisateur dans le {@code SecurityContext} ; compte supprimé entre-temps : on reste anonyme (401). */
	private void authenticate(Long userId) {
		try {
			UserDetails userDetails = userDetailsService.loadUserById(userId);
			SecurityContextHolder.getContext().setAuthentication(
					UsernamePasswordAuthenticationToken.authenticated(userDetails, null, userDetails.getAuthorities())
			);
		} catch (UsernameNotFoundException ex) {
			// Jeton valide mais compte supprimé : pas d'authentification, l'entry point renverra 401.
		}
	}
}
