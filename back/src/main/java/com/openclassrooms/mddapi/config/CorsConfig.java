package com.openclassrooms.mddapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS pour Spring Security ({@code http.cors()}).
 * Origines : {@code app.cors.allowed-origins}, séparées par des virgules (défaut {@code http://localhost:4200}).
 */
@Configuration
public class CorsConfig {

	/** Spring découpe lui-même la valeur sur les virgules pour remplir la liste. */
	@Value("${app.cors.allowed-origins:http://localhost:4200}")
	private List<String> allowedOrigins;

	/**
	 * Autorise les appels du front depuis les origines configurées, avec les méthodes HTTP utilisées par l'API.
	 * Pas d'{@code allowCredentials} : le jeton voyage dans l'en-tête {@code Authorization}, pas dans un cookie.
	 *
	 * @return la configuration CORS appliquée à toutes les routes
	 */
	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(allowedOrigins);
		config.setAllowedHeaders(List.of("*"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}
