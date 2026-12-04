package com.openclassrooms.mddapi.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Sécurité API MVP : JWT stateless (pas de session), BCrypt, CORS.
 * Public : register / login + lecture des thèmes. Le reste de {@code /api/**} exige un Bearer JWT.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

	/**
	 * Hachage des mots de passe en BCrypt (lent et salé, résistant aux attaques par force brute).
	 *
	 * @return l'encodeur utilisé à l'inscription, à la connexion et au changement de mot de passe
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * Chaîne de sécurité de l'API : sans état (pas de session ni de cookie, donc pas de CSRF),
	 * CORS limité au front, erreur 401 en JSON et filtre JWT avant l'authentification standard.
	 * Publics : {@code POST /api/auth/register}, {@code POST /api/auth/login}, {@code GET /api/topics}.
	 * <p>
	 * Le filtre JWT est créé ici avec {@code new} (et non déclaré en {@code @Component}) :
	 * il ne tourne ainsi que dans la chaîne Spring Security, une seule fois par requête.
	 *
	 * @param http configuration de sécurité HTTP
	 * @param jwtService lecture et validation des jetons
	 * @param userDetailsService chargement de l'utilisateur désigné par le jeton
	 * @param authEntryPoint réponse JSON 401
	 * @return la chaîne de filtres de l'API
	 * @throws Exception si la configuration est invalide
	 */
	@Bean
	SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			JwtService jwtService,
			MddUserDetailsService userDetailsService,
			JsonAuthEntryPoint authEntryPoint
	) throws Exception {
		http
				.csrf(AbstractHttpConfigurer::disable)
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPoint))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/topics").permitAll()
						.requestMatchers("/api/**").authenticated()
						.anyRequest().permitAll()
				)
				.addFilterBefore(
						new JwtAuthenticationFilter(jwtService, userDetailsService),
						UsernamePasswordAuthenticationFilter.class
				);

		return http.build();
	}
}
