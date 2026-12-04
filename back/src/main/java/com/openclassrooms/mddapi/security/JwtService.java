package com.openclassrooms.mddapi.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Création et lecture des jetons JWT signés en HS256.
 * Le sujet du jeton est l'identifiant de l'utilisateur ; la durée de vie vient de {@code app.jwt.expiration-ms}.
 */
@Service
public class JwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	/**
	 * Prépare la clé de signature à partir du secret configuré.
	 *
	 * @param properties secret ({@code MDD_JWT_SECRET}) et durée de vie des jetons
	 * @throws io.jsonwebtoken.security.WeakKeyException si le secret fait moins de 32 octets
	 *                                                   (minimum pour HS256) : l'application refuse alors de démarrer
	 */
	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * Émet un JWT signé pour un utilisateur.
	 *
	 * @param userId identifiant de l'utilisateur, utilisé comme sujet du jeton
	 * @return le jeton compact, à envoyer dans l'en-tête {@code Authorization: Bearer}
	 */
	public String generateToken(Long userId) {
		Date now = new Date();
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.issuedAt(now)
				.expiration(new Date(now.getTime() + properties.expirationMs()))
				.signWith(key)
				.compact();
	}

	/**
	 * Vérifie un jeton (signature et date d'expiration) et lit l'identifiant de l'utilisateur.
	 *
	 * @param token jeton compact
	 * @return l'identifiant de l'utilisateur, ou {@code null} si le jeton est invalide, falsifié ou expiré
	 */
	public Long extractUserId(String token) {
		try {
			String subject = Jwts.parser()
					.verifyWith(key)
					.build()
					.parseSignedClaims(token)
					.getPayload()
					.getSubject();
			return Long.valueOf(subject);
		} catch (JwtException | IllegalArgumentException ex) {
			return null;
		}
	}
}
