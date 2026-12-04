package com.openclassrooms.mddapi.security;

import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

	private static final String SECRET = "test_secret_key_with_at_least_32_bytes!";

	private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, 60_000));

	@Test
	void generatedTokenCarriesUserId() {
		String token = jwtService.generateToken(42L);

		assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
	}

	@Test
	void tokenSignedWithAnotherKeyIsRejected() {
		JwtService other = new JwtService(new JwtProperties("another_secret_key_with_32_bytes_min!", 60_000));

		assertThat(jwtService.extractUserId(other.generateToken(42L))).isNull();
	}

	@Test
	void expiredTokenIsRejected() {
		JwtService shortLived = new JwtService(new JwtProperties(SECRET, -1_000));

		assertThat(jwtService.extractUserId(shortLived.generateToken(42L))).isNull();
	}

	@Test
	void malformedOrEmptyTokenIsRejected() {
		assertThat(jwtService.extractUserId("not-a-jwt")).isNull();
		assertThat(jwtService.extractUserId("")).isNull();
	}

	@Test
	void secretShorterThan32BytesIsRefusedAtStartup() {
		assertThatThrownBy(() -> new JwtService(new JwtProperties("too-short", 60_000)))
				.isInstanceOf(WeakKeyException.class);
	}
}
