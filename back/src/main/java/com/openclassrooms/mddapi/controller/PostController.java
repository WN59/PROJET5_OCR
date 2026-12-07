package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.request.CreatePostRequest;
import com.openclassrooms.mddapi.dto.response.PostResponse;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST des articles (posts) et du fil d'actualité.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

	private final PostService postService;

	/** Injection des dépendances par constructeur. */
	public PostController(PostService postService) {
		this.postService = postService;
	}

	/**
	 * Liste tous les articles, du plus récent au plus ancien.
	 *
	 * @return {@code 200} avec les articles
	 */
	@GetMapping
	public ResponseEntity<List<PostResponse>> listPosts() {
		return ResponseEntity.ok(postService.findAll());
	}

	/**
	 * Fil d'actualité de l'utilisateur connecté (thèmes abonnés).
	 *
	 * @param currentUser utilisateur connecté, fourni par Spring Security à partir du JWT
	 * @param sort {@code desc} (défaut, plus récent d'abord) ou {@code asc}
	 * @return {@code 200} avec les articles des thèmes suivis
	 */
	@GetMapping("/feed")
	public ResponseEntity<List<PostResponse>> feed(
			@AuthenticationPrincipal MddUserDetails currentUser,
			@RequestParam(defaultValue = "desc") String sort
	) {
		return ResponseEntity.ok(postService.findFeed(currentUser.getId(), sort));
	}

	/**
	 * Détail d'un article.
	 *
	 * @param id identifiant de l'article
	 * @return {@code 200} avec l'article ; {@code 404} s'il n'existe pas
	 */
	@GetMapping("/{id}")
	public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
		return ResponseEntity.ok(postService.findById(id));
	}

	/**
	 * Création d'un article par l'utilisateur connecté ; auteur et date sont fixés par le serveur.
	 *
	 * @param request thème, titre et contenu
	 * @param currentUser auteur connecté, fourni par Spring Security à partir du JWT
	 * @return {@code 201} avec l'article ; {@code 400} si les données sont invalides ;
	 *         {@code 404} si le thème n'existe pas
	 */
	@PostMapping
	public ResponseEntity<PostResponse> createPost(
			@Valid @RequestBody CreatePostRequest request,
			@AuthenticationPrincipal MddUserDetails currentUser
	) {
		return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request, currentUser.getId()));
	}
}
