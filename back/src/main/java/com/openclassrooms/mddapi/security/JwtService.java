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
 * Création et validation des jetons JWT signés en HS256.
 * Le sujet du jeton est l’identifiant de l’utilisateur ; la durée de vie vient de {@code app.jwt.expiration-ms}.
 */
@Service
public class JwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	/**
	 * Prépare la clé de signature à partir du secret configuré.
	 *
	 * @param properties secret ({@code MDD_JWT_SECRET}) et durée de vie des jetons
	 * @throws IllegalStateException si le secret fait moins de 32 octets (minimum pour HS256) :
	 *                               l’application refuse alors de démarrer
	 */
	public JwtService(JwtProperties properties) {
		this.properties = properties;
		byte[] secretBytes = properties.secret().getBytes(StandardCharsets.UTF_8);
		if (secretBytes.length < 32) {
			throw new IllegalStateException(
					"app.jwt.secret doit faire au moins 32 octets (HS256). Surcharge via MDD_JWT_SECRET.");
		}
		this.key = Keys.hmacShaKeyFor(secretBytes);
	}

	/**
	 * Émet un JWT signé pour un utilisateur.
	 *
	 * @param userId identifiant de l’utilisateur, utilisé comme sujet du jeton
	 * @param username nom d’utilisateur, ajouté en information (claim {@code username})
	 * @return le jeton compact, à envoyer dans l’en-tête {@code Authorization: Bearer}
	 */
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

	/**
	 * Lit l’identifiant de l’utilisateur dans un jeton. À appeler après {@link #isValid(String)}.
	 *
	 * @param token jeton compact
	 * @return l’identifiant de l’utilisateur
	 */
	public Long extractUserId(String token) {
		return Long.valueOf(parseClaims(token).getSubject());
	}

	/**
	 * Vérifie la signature et la date d’expiration d’un jeton.
	 *
	 * @param token jeton compact
	 * @return {@code true} si le jeton est signé avec notre clé et non expiré ; {@code false} sinon
	 */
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
