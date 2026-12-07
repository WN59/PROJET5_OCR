package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.request.CreateCommentRequest;
import com.openclassrooms.mddapi.dto.response.CommentResponse;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

	/** Injection des dépendances par constructeur. */
	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	/**
	 * Liste les commentaires d'un article, du plus ancien au plus récent.
	 *
	 * @param postId identifiant de l'article
	 * @return {@code 200} avec les commentaires ; {@code 404} si l'article n'existe pas
	 */
	@GetMapping
	public ResponseEntity<List<CommentResponse>> listComments(@PathVariable Long postId) {
		return ResponseEntity.ok(commentService.findByPostId(postId));
	}

	/**
	 * Publie un commentaire sur un article ; auteur et date sont fixés par le serveur.
	 *
	 * @param postId identifiant de l'article
	 * @param request contenu du commentaire
	 * @param currentUser auteur connecté, fourni par Spring Security à partir du JWT
	 * @return {@code 201} avec le commentaire ; {@code 400} si le contenu est vide ;
	 *         {@code 404} si l'article n'existe pas
	 */
	@PostMapping
	public ResponseEntity<CommentResponse> createComment(
			@PathVariable Long postId,
			@Valid @RequestBody CreateCommentRequest request,
			@AuthenticationPrincipal MddUserDetails currentUser
	) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(commentService.create(postId, request, currentUser.getId()));
	}
}
