package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Règles métier liées aux thèmes.
 * <p>
 * Isolé du controller : la couche web ne parle qu'à ce service,
 * qui lui-même s'appuie sur {@link TopicRepository}.
 * </p>
 */
@Service
public class TopicService {

	private final TopicRepository topicRepository;

	/** Injection des dépendances par constructeur. */
	public TopicService(TopicRepository topicRepository) {
		this.topicRepository = topicRepository;
	}

	/**
	 * Récupère tous les thèmes et les mappe en DTO (pas d'entité JPA exposée).
	 *
	 * @return liste de {@link TopicResponse}, vide s'il n'y a aucun thème (jamais {@code null})
	 */
	@Transactional(readOnly = true)
	public List<TopicResponse> findAll() {
		return topicRepository.findAll().stream()
				.map(TopicResponse::fromEntity)
				.collect(Collectors.toList());
	}
}
