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
import org.springframework.security.core.Authentication;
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
	 * @param authentication authentification de l'auteur
	 * @return le commentaire créé
	 * @throws ResourceNotFoundException si l'article n'existe pas
	 */
	@Transactional
	public CommentResponse create(Long postId, CreateCommentRequest request, Authentication authentication) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Article introuvable."));
		User author = requireManagedUser(authentication);

		Comment saved = commentRepository.save(Comment.builder()
				.content(request.getContent().trim())
				.post(post)
				.author(author)
				.build());

		// Article et auteur sont déjà chargés, la date est remplie par @PrePersist : pas besoin de relire la base.
		log.info("Commentaire créé - commentId={}, postId={}, authorId={}",
				saved.getId(), postId, author.getId());
		return CommentResponse.fromEntity(saved);
	}

	private void ensurePostExists(Long postId) {
		if (!postRepository.existsById(postId)) {
			throw new ResourceNotFoundException("Article introuvable.");
		}
	}

	/** Recharge l'utilisateur connecté depuis la base pour l'utiliser dans la transaction courante. */
	private User requireManagedUser(Authentication authentication) {
		User principal = AuthService.requireCurrentUser(authentication);
		return userRepository.findById(principal.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable."));
	}
}
