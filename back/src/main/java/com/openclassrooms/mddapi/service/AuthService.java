package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.LoginRequest;
import com.openclassrooms.mddapi.dto.request.RegisterRequest;
import com.openclassrooms.mddapi.dto.request.UpdateProfileRequest;
import com.openclassrooms.mddapi.dto.response.AuthResponse;
import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.dto.response.UserProfileResponse;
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
 * Gestion des comptes : inscription, connexion (e-mail ou nom d'utilisateur), lecture et
 * modification du profil. Chaque opération réussie renvoie un JWT ({@link JwtService}).
 */
@Service
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository userRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	/** Injection des dépendances par constructeur. */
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

	/**
	 * Crée un compte. L'e-mail est normalisé en minuscules et le mot de passe haché en BCrypt.
	 *
	 * @param request e-mail, nom d'utilisateur et mot de passe (déjà validés par Bean Validation)
	 * @return le JWT du nouveau compte et son profil
	 * @throws ConflictException si l'e-mail ou le nom d'utilisateur est déjà utilisé
	 */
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

		log.info("Inscription OK - userId={}", user.getId());
		return toAuthResponse(user);
	}

	/**
	 * Authentifie un utilisateur par e-mail ou nom d'utilisateur.
	 * Le même message est renvoyé pour un compte inconnu et un mauvais mot de passe,
	 * pour ne pas révéler quels comptes existent.
	 *
	 * @param request identifiant (e-mail ou nom) et mot de passe
	 * @return un JWT et le profil de l'utilisateur
	 * @throws UnauthorizedException si l'identifiant ou le mot de passe est incorrect
	 */
	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		String login = request.getLogin().trim();
		User user = userRepository.findByEmail(login.toLowerCase())
				.or(() -> userRepository.findByUsername(login))
				.orElseThrow(() -> new UnauthorizedException("Identifiants invalides."));

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			log.warn("Échec connexion - login={}", login);
			throw new UnauthorizedException("Identifiants invalides.");
		}

		log.info("Connexion OK - userId={}", user.getId());
		return toAuthResponse(user);
	}

	/**
	 * Renvoie le profil de l'utilisateur connecté avec ses abonnements.
	 *
	 * @param authentication authentification construite par le filtre JWT
	 * @return e-mail, nom d'utilisateur et thèmes suivis
	 * @throws UnauthorizedException si la requête n'est pas authentifiée
	 */
	@Transactional(readOnly = true)
	public UserProfileResponse me(Authentication authentication) {
		User user = requireCurrentUser(authentication);
		return toProfile(user);
	}

	/**
	 * Modifie l'e-mail, le nom d'utilisateur et, s'il est renseigné, le mot de passe.
	 * Un nouveau JWT est émis car le nom d'utilisateur fait partie du jeton.
	 *
	 * @param authentication authentification de l'utilisateur connecté
	 * @param request nouvelles valeurs ; mot de passe vide = inchangé
	 * @return un JWT rafraîchi et le profil à jour
	 * @throws ConflictException si l'e-mail ou le nom est déjà pris par un autre compte
	 * @throws UnauthorizedException si le compte n'existe plus
	 */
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
		if (password != null && !password.isEmpty()) {
			user.setPasswordHash(passwordEncoder.encode(password));
		}

		User saved = userRepository.save(user);
		log.info("Profil mis à jour - userId={}", saved.getId());
		return toAuthResponse(saved);
	}

	/**
	 * Extrait l'utilisateur de l'authentification courante (utilisé par tous les services).
	 *
	 * @param authentication authentification fournie par Spring Security, éventuellement {@code null}
	 * @return l'entité {@link User} portée par le jeton
	 * @throws UnauthorizedException si la requête n'est pas authentifiée par un JWT
	 */
	public static User requireCurrentUser(Authentication authentication) {
		if (authentication == null || !(authentication.getPrincipal() instanceof MddUserDetails details)) {
			throw new UnauthorizedException("Authentification requise.");
		}
		return details.getUser();
	}

	private AuthResponse toAuthResponse(User user) {
		return AuthResponse.builder()
				.token(jwtService.generateToken(user.getId()))
				.user(toProfile(user))
				.build();
	}

	private UserProfileResponse toProfile(User user) {
		List<TopicResponse> subscriptions = subscriptionRepository.findByUserWithTopic(user).stream()
				.map(Subscription::getTopic)
				.map(topic -> TopicResponse.builder()
						.id(topic.getId())
						.name(topic.getName())
						.description(topic.getDescription())
						.build())
				.toList();

		return UserProfileResponse.builder()
				.id(user.getId())
				.email(user.getEmail())
				.username(user.getUsername())
				.subscriptions(subscriptions)
				.build();
	}
}
