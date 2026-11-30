package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.CommentDto;
import com.openclassrooms.mddapi.dto.CreateCommentRequest;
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
 * Lecture et publication des commentaires d’un article.
 */
@Service
public class CommentService {

	private static final Logger log = LoggerFactory.getLogger(CommentService.class);

	private final CommentRepository commentRepository;
	private final PostRepository postRepository;
	private final UserRepository userRepository;

	public CommentService(
			CommentRepository commentRepository,
			PostRepository postRepository,
			UserRepository userRepository
	) {
		this.commentRepository = commentRepository;
		this.postRepository = postRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<CommentDto> findByPostId(Long postId) {
		ensurePostExists(postId);
		return commentRepository.findByPostIdWithAuthor(postId).stream()
				.map(CommentDto::fromEntity)
				.toList();
	}

	@Transactional
	public CommentDto create(Long postId, CreateCommentRequest request, Authentication authentication) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> ResourceNotFoundException.of("Post", postId));
		User author = requireManagedUser(authentication);

		Comment saved = commentRepository.save(Comment.builder()
				.content(request.getContent().trim())
				.post(post)
				.author(author)
				.build());

		Comment loaded = commentRepository.findByIdWithDetails(saved.getId())
				.orElseThrow(() -> ResourceNotFoundException.of("Comment", saved.getId()));

		log.info("Commentaire créé — commentId={}, postId={}, authorId={}",
				loaded.getId(), postId, author.getId());
		return CommentDto.fromEntity(loaded);
	}

	private void ensurePostExists(Long postId) {
		if (!postRepository.existsById(postId)) {
			throw ResourceNotFoundException.of("Post", postId);
		}
	}

	private User requireManagedUser(Authentication authentication) {
		User principal = AuthService.requireCurrentUser(authentication);
		return userRepository.findById(principal.getId())
				.orElseThrow(() -> ResourceNotFoundException.of("User", principal.getId()));
	}
}
