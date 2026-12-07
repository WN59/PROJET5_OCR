package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.UnauthorizedException;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private CurrentUserService currentUserService;

	private User alice;
	private Authentication auth;

	@BeforeEach
	void setUp() {
		alice = User.builder().id(1L).email("alice@mdd.local").username("alice").passwordHash("h").build();
		MddUserDetails details = new MddUserDetails(alice);
		auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
	}

	@Test
	void fromTokenReturnsUserWithoutDatabaseAccess() {
		assertThat(currentUserService.fromToken(auth)).isSameAs(alice);
		verifyNoInteractions(userRepository);
	}

	@Test
	void fromTokenRejectsMissingOrForeignAuthentication() {
		assertThatThrownBy(() -> currentUserService.fromToken(null))
				.isInstanceOf(UnauthorizedException.class);
		Authentication anonymous = new UsernamePasswordAuthenticationToken("anonymous", null);
		assertThatThrownBy(() -> currentUserService.fromToken(anonymous))
				.isInstanceOf(UnauthorizedException.class);
	}

	@Test
	void loadReloadsUserFromDatabase() {
		User managed = User.builder().id(1L).email("alice@mdd.local").username("alice").passwordHash("h").build();
		when(userRepository.findById(1L)).thenReturn(Optional.of(managed));

		assertThat(currentUserService.load(auth)).isSameAs(managed);
	}

	@Test
	void loadRejectsAccountDeletedSinceLogin() {
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> currentUserService.load(auth))
				.isInstanceOf(UnauthorizedException.class)
				.hasMessage("Authentification requise.");
	}
}
