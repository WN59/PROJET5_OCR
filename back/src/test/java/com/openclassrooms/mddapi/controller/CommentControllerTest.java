package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.response.CommentResponse;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.security.JsonAuthEntryPoint;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.security.MddUserDetailsService;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.CommentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentController.class)
// Vraie configuration de sécurité, filtres actifs : with(user(ALICE)) authentifie la requête
// et @AuthenticationPrincipal transmet cet utilisateur au contrôleur.
@Import({SecurityConfig.class, JsonAuthEntryPoint.class})
class CommentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	// Dépendances de la vraie SecurityConfig (le filtre JWT n'intervient pas : pas d'en-tête Authorization).
	@MockitoBean
	private JwtService jwtService;

	@MockitoBean
	private MddUserDetailsService userDetailsService;

	/** Utilisateur connecté simulé (id 1), transmis au contrôleur par {@code @AuthenticationPrincipal}. */
	private static final MddUserDetails ALICE = new MddUserDetails(
			User.builder().id(1L).username("alice").email("alice@mdd.local").passwordHash("hash").build());

	@MockitoBean
	private CommentService commentService;

	@Test
	void listComments_returnsJsonArray() throws Exception {
		when(commentService.findByPostId(1L)).thenReturn(List.of(sampleComment()));

		mockMvc.perform(get("/api/posts/1/comments").with(user(ALICE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].content").value("Bravo"))
				.andExpect(jsonPath("$[0].authorUsername").value("bob"));
	}

	@Test
	void createComment_returnsCreated() throws Exception {
		when(commentService.create(eq(1L), any(), eq(1L)))
				.thenReturn(sampleComment());

		mockMvc.perform(post("/api/posts/1/comments")
						.with(user(ALICE))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"content":"Bravo"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.content").value("Bravo"));
	}

	private static CommentResponse sampleComment() {
		return CommentResponse.builder()
				.id(1L)
				.content("Bravo")
				.postId(1L)
				.authorId(2L)
				.authorUsername("bob")
				.createdAt(Instant.parse("2026-01-01T12:00:00Z"))
				.build();
	}
}
