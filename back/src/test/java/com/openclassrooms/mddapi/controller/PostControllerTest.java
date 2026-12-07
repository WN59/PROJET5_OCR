package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.response.PostResponse;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.security.JsonAuthEntryPoint;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.security.MddUserDetailsService;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.PostService;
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

@WebMvcTest(PostController.class)
// Vraie configuration de sécurité, filtres actifs : with(user(ALICE)) authentifie la requête
// et @AuthenticationPrincipal transmet cet utilisateur au contrôleur.
@Import({SecurityConfig.class, JsonAuthEntryPoint.class})
class PostControllerTest {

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
	private PostService postService;

	@Test
	void listPosts_returnsJsonArray() throws Exception {
		when(postService.findAll()).thenReturn(List.of(samplePost()));

		mockMvc.perform(get("/api/posts").with(user(ALICE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Hello"))
				.andExpect(jsonPath("$[0].authorUsername").value("alice"));
	}

	@Test
	void feed_returnsJsonArray() throws Exception {
		when(postService.findFeed(eq(1L), eq("desc")))
				.thenReturn(List.of(samplePost()));

		mockMvc.perform(get("/api/posts/feed").with(user(ALICE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Hello"));
	}

	@Test
	void getPost_returnsPostResponse() throws Exception {
		when(postService.findById(1L)).thenReturn(samplePost());

		mockMvc.perform(get("/api/posts/1").with(user(ALICE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.topicName").value("Java"));
	}

	@Test
	void createPost_returnsCreated() throws Exception {
		when(postService.create(any(), eq(1L))).thenReturn(samplePost());

		mockMvc.perform(post("/api/posts")
						.with(user(ALICE))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Hello","content":"World","topicId":1}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Hello"));
	}

	@Test
	void feed_withoutUser_returnsJson401() throws Exception {
		mockMvc.perform(get("/api/posts/feed"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	private static PostResponse samplePost() {
		return PostResponse.builder()
				.id(1L)
				.title("Hello")
				.content("World")
				.topicId(1L)
				.topicName("Java")
				.authorId(1L)
				.authorUsername("alice")
				.createdAt(Instant.parse("2026-01-01T10:00:00Z"))
				.build();
	}
}
