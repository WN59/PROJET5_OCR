package com.openclassrooms.mddapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Création et validation des jetons JWT (HS256).
 */
@Service
public class JwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	public JwtService(JwtProperties properties) {
		this.properties = properties;
		byte[] secretBytes = properties.secret().getBytes(StandardCharsets.UTF_8);
		if (secretBytes.length < 32) {
			throw new IllegalStateException(
					"app.jwt.secret doit faire au moins 32 octets (HS256). Surcharge via MDD_JWT_SECRET.");
		}
		this.key = Keys.hmacShaKeyFor(secretBytes);
	}

	/** Émet un JWT dont le subject est l’id utilisateur. */
	public String generateToken(Long userId, String username) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + properties.expirationMs());
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("username", username)
				.issuedAt(now)
				.expiration(expiry)
				.signWith(key)
				.compact();
	}

	public Long extractUserId(String token) {
		return Long.valueOf(parseClaims(token).getSubject());
	}

	public boolean isValid(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}

	private Claims parseClaims(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}
