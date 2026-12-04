package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ConflictException;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Abonnement / désabonnement d'un utilisateur à un thème.
 */
@Service
public class SubscriptionService {

	private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

	private final SubscriptionRepository subscriptionRepository;
	private final TopicRepository topicRepository;
	private final UserRepository userRepository;

	/** Injection des dépendances par constructeur. */
	public SubscriptionService(
			SubscriptionRepository subscriptionRepository,
			TopicRepository topicRepository,
			UserRepository userRepository
	) {
		this.subscriptionRepository = subscriptionRepository;
		this.topicRepository = topicRepository;
		this.userRepository = userRepository;
	}

	/**
	 * Abonne l'utilisateur connecté à un thème.
	 *
	 * @param topicId identifiant du thème
	 * @param authentication authentification de l'utilisateur
	 * @return le thème suivi
	 * @throws ResourceNotFoundException si le thème n'existe pas
	 * @throws ConflictException si l'utilisateur est déjà abonné
	 */
	@Transactional
	public TopicResponse subscribe(Long topicId, Authentication authentication) {
		User user = requireManagedUser(authentication);
		Topic topic = topicRepository.findById(topicId)
				.orElseThrow(() -> new ResourceNotFoundException("Thème introuvable."));

		if (subscriptionRepository.existsByUserAndTopic(user, topic)) {
			throw new ConflictException("Vous êtes déjà abonné à ce thème.");
		}

		subscriptionRepository.save(Subscription.builder()
				.user(user)
				.topic(topic)
				.build());

		log.info("Abonnement OK - userId={}, topicId={}", user.getId(), topicId);
		return TopicResponse.fromEntity(topic);
	}

	/**
	 * Désabonne l'utilisateur connecté d'un thème.
	 *
	 * @param topicId identifiant du thème
	 * @param authentication authentification de l'utilisateur
	 * @throws ResourceNotFoundException si le thème n'existe pas ou si l'utilisateur n'y est pas abonné
	 */
	@Transactional
	public void unsubscribe(Long topicId, Authentication authentication) {
		User user = requireManagedUser(authentication);
		Topic topic = topicRepository.findById(topicId)
				.orElseThrow(() -> new ResourceNotFoundException("Thème introuvable."));

		Subscription subscription = subscriptionRepository.findByUserAndTopic(user, topic)
				.orElseThrow(() -> new ResourceNotFoundException("Vous n'êtes pas abonné à ce thème."));

		subscriptionRepository.delete(subscription);
		log.info("Désabonnement OK - userId={}, topicId={}", user.getId(), topicId);
	}

	/** Recharge l'utilisateur connecté depuis la base pour l'utiliser dans la transaction courante. */
	private User requireManagedUser(Authentication authentication) {
		User principal = AuthService.requireCurrentUser(authentication);
		return userRepository.findById(principal.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable."));
	}
}
