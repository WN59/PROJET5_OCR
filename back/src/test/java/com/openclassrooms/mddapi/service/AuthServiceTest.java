package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.LoginRequest;
import com.openclassrooms.mddapi.dto.request.RegisterRequest;
import com.openclassrooms.mddapi.dto.request.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.response.AuthResponse;
import com.openclassrooms.mddapi.dto.response.UserProfileResponse;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ConflictException;
import com.openclassrooms.mddapi.exception.UnauthorizedException;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private SubscriptionRepository subscriptionRepository;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private JwtService jwtService;

	@InjectMocks
	private AuthService authService;

	private static User alice() {
		return User.builder().id(1L).email("alice@mdd.local").username("alice").passwordHash("hash").build();
	}

	private static Authentication authOf(User user) {
		MddUserDetails details = new MddUserDetails(user);
		return new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
	}

	@Nested
	class Register {

		private RegisterRequest request(String email, String username) {
			RegisterRequest request = new RegisterRequest();
			request.setEmail(email);
			request.setUsername(username);
			request.setPassword("Password1!");
			return request;
		}

		@Test
		void createsUserWithNormalizedEmailAndHashedPassword() {
			when(passwordEncoder.encode("Password1!")).thenReturn("bcrypt-hash");
			when(userRepository.save(any(User.class))).thenAnswer(inv -> {
				User saved = inv.getArgument(0);
				saved.setId(5L);
				return saved;
			});
			when(subscriptionRepository.findByUserWithTopic(any())).thenReturn(List.of());
			when(jwtService.generateToken(5L)).thenReturn("jwt");

			AuthResponse response = authService.register(request("  New@MDD.local ", " newbie "));

			ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
			verify(userRepository).save(saved.capture());
			assertThat(saved.getValue().getEmail()).isEqualTo("new@mdd.local");
			assertThat(saved.getValue().getUsername()).isEqualTo("newbie");
			assertThat(saved.getValue().getPasswordHash()).isEqualTo("bcrypt-hash");
			assertThat(response.getToken()).isEqualTo("jwt");
			assertThat(response.getType()).isEqualTo("Bearer");
			assertThat(response.getUser().getSubscriptions()).isEmpty();
		}

		@Test
		void rejectsDuplicateEmail() {
			when(userRepository.existsByEmail("alice@mdd.local")).thenReturn(true);

			assertThatThrownBy(() -> authService.register(request("alice@mdd.local", "other")))
					.isInstanceOf(ConflictException.class)
					.hasMessageContaining("e-mail");
			verify(userRepository, never()).save(any());
		}

		@Test
		void rejectsDuplicateUsername() {
			when(userRepository.existsByUsername("alice")).thenReturn(true);

			assertThatThrownBy(() -> authService.register(request("new@mdd.local", "alice")))
					.isInstanceOf(ConflictException.class)
					.hasMessageContaining("nom d'utilisateur");
		}
	}

	@Nested
	class Login {

		private LoginRequest request(String login, String password) {
			LoginRequest request = new LoginRequest();
			request.setLogin(login);
			request.setPassword(password);
			return request;
		}

		@Test
		void acceptsEmailCaseInsensitive() {
			when(userRepository.findByEmail("alice@mdd.local")).thenReturn(Optional.of(alice()));
			when(passwordEncoder.matches("Password1!", "hash")).thenReturn(true);
			when(jwtService.generateToken(1L)).thenReturn("jwt");

			AuthResponse response = authService.login(request(" Alice@MDD.local ", "Password1!"));

			assertThat(response.getToken()).isEqualTo("jwt");
			assertThat(response.getUser().getUsername()).isEqualTo("alice");
		}

		@Test
		void acceptsUsername() {
			when(userRepository.findByEmail("alice")).thenReturn(Optional.empty());
			when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice()));
			when(passwordEncoder.matches("Password1!", "hash")).thenReturn(true);
			when(jwtService.generateToken(1L)).thenReturn("jwt");

			assertThat(authService.login(request("alice", "Password1!")).getToken()).isEqualTo("jwt");
		}

		@Test
		void rejectsUnknownUser() {
			when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
			when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

			assertThatThrownBy(() -> authService.login(request("ghost", "Password1!")))
					.isInstanceOf(UnauthorizedException.class);
		}

		@Test
		void rejectsWrongPasswordWithSameMessage() {
			when(userRepository.findByEmail("alice")).thenReturn(Optional.empty());
			when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice()));
			when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

			// Même message que pour un utilisateur inconnu : on ne révèle pas quels comptes existent.
			assertThatThrownBy(() -> authService.login(request("alice", "wrong")))
					.isInstanceOf(UnauthorizedException.class)
					.hasMessage("Identifiants invalides.");
		}
	}

	@Test
	void meReturnsProfileWithSubscriptions() {
		User alice = alice();
		Topic java = Topic.builder().id(3L).name("Java").description("JVM").build();
		when(subscriptionRepository.findByUserWithTopic(alice))
				.thenReturn(List.of(Subscription.builder().user(alice).topic(java).build()));

		UserProfileResponse profile = authService.me(authOf(alice));

		assertThat(profile.getEmail()).isEqualTo("alice@mdd.local");
		assertThat(profile.getSubscriptions()).extracting("name").containsExactly("Java");
	}

	@Test
	void requireCurrentUserRejectsMissingAuthentication() {
		assertThatThrownBy(() -> AuthService.requireCurrentUser(null))
				.isInstanceOf(UnauthorizedException.class);
		Authentication anonymous = new UsernamePasswordAuthenticationToken("anonymous", null);
		assertThatThrownBy(() -> AuthService.requireCurrentUser(anonymous))
				.isInstanceOf(UnauthorizedException.class);
	}

	@Nested
	class UpdateProfile {

		private UpdateProfileRequest request(String email, String username, String password) {
			UpdateProfileRequest request = new UpdateProfileRequest();
			request.setEmail(email);
			request.setUsername(username);
			request.setPassword(password);
			return request;
		}

		@Test
		void updatesFieldsAndPasswordThenReturnsFreshToken() {
			User alice = alice();
			when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
			when(userRepository.findByEmail("alice2@mdd.local")).thenReturn(Optional.empty());
			when(userRepository.findByUsername("alice2")).thenReturn(Optional.empty());
			when(passwordEncoder.encode("NewPass1!")).thenReturn("new-hash");
			when(userRepository.save(alice)).thenReturn(alice);
			when(jwtService.generateToken(1L)).thenReturn("new-jwt");

			AuthResponse response = authService.updateProfile(authOf(alice()),
					request("Alice2@mdd.local", "alice2", "NewPass1!"));

			assertThat(alice.getEmail()).isEqualTo("alice2@mdd.local");
			assertThat(alice.getUsername()).isEqualTo("alice2");
			assertThat(alice.getPasswordHash()).isEqualTo("new-hash");
			assertThat(response.getToken()).isEqualTo("new-jwt");
		}

		@Test
		void keepsPasswordWhenFieldIsEmpty() {
			User alice = alice();
			when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
			when(userRepository.findByEmail("alice@mdd.local")).thenReturn(Optional.of(alice));
			when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));
			when(userRepository.save(alice)).thenReturn(alice);

			authService.updateProfile(authOf(alice), request("alice@mdd.local", "alice", ""));

			assertThat(alice.getPasswordHash()).isEqualTo("hash");
			verify(passwordEncoder, never()).encode(anyString());
		}

		@Test
		void rejectsEmailUsedByAnotherUser() {
			User bob = User.builder().id(2L).email("bob@mdd.local").username("bob").passwordHash("h").build();
			when(userRepository.findById(1L)).thenReturn(Optional.of(alice()));
			when(userRepository.findByEmail("bob@mdd.local")).thenReturn(Optional.of(bob));

			assertThatThrownBy(() -> authService.updateProfile(authOf(alice()), request("bob@mdd.local", "alice", "")))
					.isInstanceOf(ConflictException.class);
		}

		@Test
		void rejectsUsernameUsedByAnotherUser() {
			User bob = User.builder().id(2L).email("bob@mdd.local").username("bob").passwordHash("h").build();
			when(userRepository.findById(1L)).thenReturn(Optional.of(alice()));
			when(userRepository.findByEmail("alice@mdd.local")).thenReturn(Optional.empty());
			when(userRepository.findByUsername("bob")).thenReturn(Optional.of(bob));

			assertThatThrownBy(() -> authService.updateProfile(authOf(alice()), request("alice@mdd.local", "bob", "")))
					.isInstanceOf(ConflictException.class);
		}

		@Test
		void rejectsDeletedAccount() {
			when(userRepository.findById(1L)).thenReturn(Optional.empty());

			assertThatThrownBy(() -> authService.updateProfile(authOf(alice()), request("a@mdd.local", "alice", "")))
					.isInstanceOf(UnauthorizedException.class);
		}
	}
}
