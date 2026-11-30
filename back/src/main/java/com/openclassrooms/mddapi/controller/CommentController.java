package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.CommentDto;
import com.openclassrooms.mddapi.dto.CreateCommentRequest;
import com.openclassrooms.mddapi.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST des commentaires rattachés à un article.
 */
@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	/** Liste les commentaires d’un article (du plus ancien au plus récent). */
	@GetMapping
	public ResponseEntity<List<CommentDto>> listComments(@PathVariable Long postId) {
		return ResponseEntity.ok(commentService.findByPostId(postId));
	}

	/** Publie un commentaire sur l’article. */
	@PostMapping
	public ResponseEntity<CommentDto> createComment(
			@PathVariable Long postId,
			@Valid @RequestBody CreateCommentRequest request,
			Authentication authentication
	) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(commentService.create(postId, request, authentication));
	}
}
