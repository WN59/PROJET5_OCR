package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.service.SubscriptionService;
import com.openclassrooms.mddapi.service.TopicService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST des thèmes (topics) et des abonnements associés.
 */
@RestController
@RequestMapping("/api/topics")
public class TopicController {

	private final TopicService topicService;
	private final SubscriptionService subscriptionService;

	/** Injection des dépendances par constructeur. */
	public TopicController(TopicService topicService, SubscriptionService subscriptionService) {
		this.topicService = topicService;
		this.subscriptionService = subscriptionService;
	}

	/**
	 * Liste tous les thèmes présents en base.
	 *
	 * @return {@code 200 OK} avec la liste JSON des {@link TopicResponse}
	 */
	@GetMapping
	public ResponseEntity<List<TopicResponse>> listTopics() {
		return ResponseEntity.ok(topicService.findAll());
	}

	/**
	 * Abonne l'utilisateur authentifié au thème donné.
	 *
	 * @param topicId identifiant du thème
	 * @param currentUser utilisateur connecté, fourni par Spring Security à partir du JWT
	 * @return {@code 201} avec le thème suivi ; {@code 404} si le thème n'existe pas ;
	 *         {@code 409} si l'utilisateur est déjà abonné
	 */
	@PostMapping("/{topicId}/subscribe")
	public ResponseEntity<TopicResponse> subscribe(
			@PathVariable Long topicId,
			@AuthenticationPrincipal MddUserDetails currentUser
	) {
		TopicResponse topic = subscriptionService.subscribe(topicId, currentUser.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(topic);
	}

	/**
	 * Désabonne l'utilisateur authentifié du thème donné.
	 *
	 * @param topicId identifiant du thème
	 * @param currentUser utilisateur connecté, fourni par Spring Security à partir du JWT
	 * @return {@code 204} ; {@code 404} si le thème n'existe pas ou si l'utilisateur n'y est pas abonné
	 */
	@DeleteMapping("/{topicId}/subscribe")
	public ResponseEntity<Void> unsubscribe(
			@PathVariable Long topicId,
			@AuthenticationPrincipal MddUserDetails currentUser
	) {
		subscriptionService.unsubscribe(topicId, currentUser.getId());
		return ResponseEntity.noContent().build();
	}
}
