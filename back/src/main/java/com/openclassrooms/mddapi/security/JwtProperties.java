package com.openclassrooms.mddapi.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriétés JWT lues depuis {@code app.jwt.*}.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
