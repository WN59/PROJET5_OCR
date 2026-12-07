package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.CreateCommentRequest;
import com.openclassrooms.mddapi.dto.response.CommentResponse;
import com.openclassrooms.mddapi.entity.Comment;
import com.openclassrooms.mddapi.entity.Post;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.CommentRepository;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lecture et publication des commentaires d'un article.
 */
@Service
public class CommentService {

	private static final Logger log = LoggerFactory.getLogger(CommentService.class);

	private final CommentRepository commentRepository;
	private final PostRepository postRepository;
	private final UserRepository userRepository;

	/** Injection des dépendances par constructeur. */
	public CommentService(
			CommentRepository commentRepository,
			PostRepository postRepository,
			UserRepository userRepository
	) {
		this.commentRepository = commentRepository;
		this.postRepository = postRepository;
		this.userRepository = userRepository;
	}

	/**
	 * Liste les commentaires d'un article, du plus ancien au plus récent.
	 *
	 * @param postId identifiant de l'article
	 * @return les commentaires avec leur auteur
	 * @throws ResourceNotFoundException si l'article n'existe pas
	 */
	@Transactional(readOnly = true)
	public List<CommentResponse> findByPostId(Long postId) {
		ensurePostExists(postId);
		return commentRepository.findByPostIdWithAuthor(postId).stream()
				.map(CommentResponse::fromEntity)
				.toList();
	}

	/**
	 * Publie un commentaire. L'auteur (utilisateur connecté) et la date sont fixés par le serveur ;
	 * un commentaire porte toujours sur un article (pas de sous-commentaire).
	 *
	 * @param postId identifiant de l'article commenté
	 * @param request contenu du commentaire
	 * @param userId identifiant de l'auteur (utilisateur connecté)
	 * @return le commentaire créé
	 * @throws ResourceNotFoundException si l'article n'existe pas
	 */
	@Transactional
	public CommentResponse create(Long postId, CreateCommentRequest request, Long userId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Article introuvable."));
		// Référence vers l'auteur : Hibernate ne lit la ligne que lorsque la réponse demande son nom.
		User author = userRepository.getReferenceById(userId);

		Comment saved = commentRepository.save(Comment.builder()
				.content(request.getContent().trim())
				.post(post)
				.author(author)
				.build());

		// La date est remplie par @PrePersist : la réponse se construit sans relire le commentaire.
		log.info("Commentaire créé - commentId={}, postId={}, authorId={}",
				saved.getId(), postId, userId);
		return CommentResponse.fromEntity(saved);
	}

	private void ensurePostExists(Long postId) {
		if (!postRepository.existsById(postId)) {
			throw new ResourceNotFoundException("Article introuvable.");
		}
	}
}
