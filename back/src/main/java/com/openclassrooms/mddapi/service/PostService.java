package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.CreatePostRequest;
import com.openclassrooms.mddapi.dto.response.PostResponse;
import com.openclassrooms.mddapi.entity.Post;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Création, consultation et fil d'actualité des articles.
 */
@Service
public class PostService {

	private static final Logger log = LoggerFactory.getLogger(PostService.class);

	private final PostRepository postRepository;
	private final TopicRepository topicRepository;
	private final UserRepository userRepository;
	private final SubscriptionRepository subscriptionRepository;

	/** Injection des dépendances par constructeur. */
	public PostService(
			PostRepository postRepository,
			TopicRepository topicRepository,
			UserRepository userRepository,
			SubscriptionRepository subscriptionRepository
	) {
		this.postRepository = postRepository;
		this.topicRepository = topicRepository;
		this.userRepository = userRepository;
		this.subscriptionRepository = subscriptionRepository;
	}

	/**
	 * Liste tous les articles, du plus récent au plus ancien, avec leur auteur et leur thème.
	 *
	 * @return les articles (liste vide s'il n'y en a aucun)
	 */
	@Transactional(readOnly = true)
	public List<PostResponse> findAll() {
		return postRepository.findAllWithDetails().stream()
				.map(PostResponse::fromEntity)
				.toList();
	}

	/**
	 * Renvoie un article avec son auteur et son thème.
	 *
	 * @param id identifiant de l'article
	 * @return l'article
	 * @throws ResourceNotFoundException si l'article n'existe pas
	 */
	@Transactional(readOnly = true)
	public PostResponse findById(Long id) {
		return postRepository.findByIdWithDetails(id)
				.map(PostResponse::fromEntity)
				.orElseThrow(() -> new ResourceNotFoundException("Article introuvable."));
	}

	/**
	 * Fil d'actualité : articles des thèmes auxquels l'utilisateur est abonné.
	 *
	 * @param authentication authentification de l'utilisateur connecté
	 * @param sort {@code asc} (plus ancien d'abord) ou {@code desc} (défaut, plus récent d'abord) ;
	 *             toute autre valeur vaut {@code desc}
	 * @return les articles des thèmes suivis ; liste vide sans abonnement
	 */
	@Transactional(readOnly = true)
	public List<PostResponse> findFeed(Authentication authentication, String sort) {
		User user = requireManagedUser(authentication);
		List<Long> topicIds = subscriptionRepository.findByUserWithTopic(user).stream()
				.map(Subscription::getTopic)
				.map(Topic::getId)
				.toList();

		if (topicIds.isEmpty()) {
			return List.of();
		}

		boolean ascending = sort != null && sort.trim().toLowerCase(Locale.ROOT).equals("asc");
		List<Post> posts = ascending
				? postRepository.findByTopicIdsOrderByCreatedAtAsc(topicIds)
				: postRepository.findByTopicIdsOrderByCreatedAtDesc(topicIds);

		log.debug("Feed - userId={}, topics={}, posts={}, sort={}",
				user.getId(), topicIds.size(), posts.size(), ascending ? "asc" : "desc");

		return posts.stream().map(PostResponse::fromEntity).toList();
	}

	/**
	 * Publie un article. L'auteur (utilisateur connecté) et la date sont fixés par le serveur.
	 *
	 * @param request thème, titre et contenu (titre et contenu sont nettoyés des espaces)
	 * @param authentication authentification de l'auteur
	 * @return l'article créé
	 * @throws ResourceNotFoundException si le thème n'existe pas
	 */
	@Transactional
	public PostResponse create(CreatePostRequest request, Authentication authentication) {
		User author = requireManagedUser(authentication);
		Topic topic = topicRepository.findById(request.getTopicId())
				.orElseThrow(() -> new ResourceNotFoundException("Thème introuvable."));

		Post post = postRepository.save(Post.builder()
				.title(request.getTitle().trim())
				.content(request.getContent().trim())
				.topic(topic)
				.author(author)
				.build());

		// Auteur et thème sont déjà chargés, la date est remplie par @PrePersist : pas besoin de relire la base.
		log.info("Article créé - postId={}, authorId={}, topicId={}",
				post.getId(), author.getId(), topic.getId());
		return PostResponse.fromEntity(post);
	}

	/** Recharge l'utilisateur connecté depuis la base pour l'utiliser dans la transaction courante. */
	private User requireManagedUser(Authentication authentication) {
		User principal = AuthService.requireCurrentUser(authentication);
		return userRepository.findById(principal.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable."));
	}
}
