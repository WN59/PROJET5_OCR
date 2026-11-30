package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.TopicDto;
import com.openclassrooms.mddapi.service.SubscriptionService;
import com.openclassrooms.mddapi.service.TopicService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

	public TopicController(TopicService topicService, SubscriptionService subscriptionService) {
		this.topicService = topicService;
		this.subscriptionService = subscriptionService;
	}

	/**
	 * Liste tous les thèmes présents en base.
	 *
	 * @return {@code 200 OK} avec la liste JSON des {@link TopicDto}
	 */
	@GetMapping
	public ResponseEntity<List<TopicDto>> listTopics() {
		return ResponseEntity.ok(topicService.findAll());
	}

	/**
	 * Abonne l’utilisateur authentifié au thème donné.
	 *
	 * @return {@code 201 Created} + thème abonné
	 */
	@PostMapping("/{topicId}/subscribe")
	public ResponseEntity<TopicDto> subscribe(
			@PathVariable Long topicId,
			Authentication authentication
	) {
		TopicDto topic = subscriptionService.subscribe(topicId, authentication);
		return ResponseEntity.status(HttpStatus.CREATED).body(topic);
	}

	/**
	 * Désabonne l’utilisateur authentifié du thème donné.
	 *
	 * @return {@code 204 No Content}
	 */
	@DeleteMapping("/{topicId}/subscribe")
	public ResponseEntity<Void> unsubscribe(
			@PathVariable Long topicId,
			Authentication authentication
	) {
		subscriptionService.unsubscribe(topicId, authentication);
		return ResponseEntity.noContent().build();
	}
}
