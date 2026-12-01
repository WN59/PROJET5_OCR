package com.openclassrooms.mddapi.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriétés JWT lues depuis {@code app.jwt.*}.
 *
 * @param secret       clé de signature HS256 (au moins 32 octets), fournie par {@code MDD_JWT_SECRET}
 * @param expirationMs durée de vie d'un jeton en millisecondes
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
