package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.CommentDto;
import com.openclassrooms.mddapi.security.JwtAuthenticationFilter;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.CommentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
		controllers = CommentController.class,
		excludeAutoConfiguration = {
				SecurityAutoConfiguration.class,
				SecurityFilterAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class
		},
		excludeFilters = @ComponentScan.Filter(
				type = FilterType.ASSIGNABLE_TYPE,
				classes = {SecurityConfig.class, JwtAuthenticationFilter.class}
		)
)
@AutoConfigureMockMvc(addFilters = false)
class CommentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CommentService commentService;

	@Test
	void listComments_returnsJsonArray() throws Exception {
		when(commentService.findByPostId(1L)).thenReturn(List.of(sampleComment()));

		mockMvc.perform(get("/api/posts/1/comments"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].content").value("Bravo"))
				.andExpect(jsonPath("$[0].authorUsername").value("bob"));
	}

	@Test
	void createComment_returnsCreated() throws Exception {
		when(commentService.create(eq(1L), any(), nullable(Authentication.class)))
				.thenReturn(sampleComment());

		mockMvc.perform(post("/api/posts/1/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"content":"Bravo"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.content").value("Bravo"));
	}

	private static CommentDto sampleComment() {
		return CommentDto.builder()
				.id(1L)
				.content("Bravo")
				.postId(1L)
				.authorId(2L)
				.authorUsername("bob")
				.createdAt(Instant.parse("2026-01-01T12:00:00Z"))
				.build();
	}
}
