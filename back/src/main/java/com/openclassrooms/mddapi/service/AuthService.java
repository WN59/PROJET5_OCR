package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.AuthResponse;
import com.openclassrooms.mddapi.dto.LoginRequest;
import com.openclassrooms.mddapi.dto.RegisterRequest;
import com.openclassrooms.mddapi.dto.TopicDto;
import com.openclassrooms.mddapi.dto.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.UserProfileDto;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ConflictException;
import com.openclassrooms.mddapi.exception.UnauthorizedException;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Inscription, connexion JWT et lecture du profil.
 */
@Service
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private static final java.util.regex.Pattern PASSWORD_PATTERN = java.util.regex.Pattern.compile(
			"^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$"
	);

	private final UserRepository userRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(
			UserRepository userRepository,
			SubscriptionRepository subscriptionRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService
	) {
		this.userRepository = userRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = request.getEmail().trim().toLowerCase();
		String username = request.getUsername().trim();

		if (userRepository.existsByEmail(email)) {
			throw new ConflictException("Cet e-mail est déjà utilisé.");
		}
		if (userRepository.existsByUsername(username)) {
			throw new ConflictException("Ce nom d'utilisateur est déjà utilisé.");
		}

		User user = userRepository.save(User.builder()
				.email(email)
				.username(username)
				.passwordHash(passwordEncoder.encode(request.getPassword()))
				.build());

		log.info("Inscription OK — userId={}", user.getId());
		return toAuthResponse(user);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		String login = request.getLogin().trim();
		User user = userRepository.findByEmail(login.toLowerCase())
				.or(() -> userRepository.findByUsername(login))
				.orElseThrow(() -> new UnauthorizedException("Identifiants invalides."));

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			log.warn("Échec connexion — login={}", login);
			throw new UnauthorizedException("Identifiants invalides.");
		}

		log.info("Connexion OK — userId={}", user.getId());
		return toAuthResponse(user);
	}

	@Transactional(readOnly = true)
	public UserProfileDto me(Authentication authentication) {
		User user = requireCurrentUser(authentication);
		return toProfile(user);
	}

	@Transactional
	public AuthResponse updateProfile(Authentication authentication, UpdateProfileRequest request) {
		User current = requireCurrentUser(authentication);
		User user = userRepository.findById(current.getId())
				.orElseThrow(() -> new UnauthorizedException("Authentification requise."));

		String email = request.getEmail().trim().toLowerCase();
		String username = request.getUsername().trim();

		userRepository.findByEmail(email)
				.filter(other -> !other.getId().equals(user.getId()))
				.ifPresent(other -> {
					throw new ConflictException("Cet e-mail est déjà utilisé.");
				});
		userRepository.findByUsername(username)
				.filter(other -> !other.getId().equals(user.getId()))
				.ifPresent(other -> {
					throw new ConflictException("Ce nom d'utilisateur est déjà utilisé.");
				});

		user.setEmail(email);
		user.setUsername(username);

		String password = request.getPassword();
		if (password != null && !password.isBlank()) {
			if (!PASSWORD_PATTERN.matcher(password).matches()) {
				throw new IllegalArgumentException(
						"Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.");
			}
			user.setPasswordHash(passwordEncoder.encode(password));
		}

		User saved = userRepository.save(user);
		log.info("Profil mis à jour — userId={}", saved.getId());
		return toAuthResponse(saved);
	}

	public static User requireCurrentUser(Authentication authentication) {
		if (authentication == null || !(authentication.getPrincipal() instanceof MddUserDetails details)) {
			throw new UnauthorizedException("Authentification requise.");
		}
		return details.getUser();
	}

	private AuthResponse toAuthResponse(User user) {
		return AuthResponse.builder()
				.token(jwtService.generateToken(user.getId(), user.getUsername()))
				.user(toProfile(user))
				.build();
	}

	private UserProfileDto toProfile(User user) {
		List<TopicDto> subscriptions = subscriptionRepository.findByUser(user).stream()
				.map(Subscription::getTopic)
				.map(topic -> TopicDto.builder()
						.id(topic.getId())
						.name(topic.getName())
						.description(topic.getDescription())
						.build())
				.toList();

		return UserProfileDto.builder()
				.id(user.getId())
				.email(user.getEmail())
				.username(user.getUsername())
				.subscriptions(subscriptions)
				.build();
	}
}
