package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.PostDto;
import com.openclassrooms.mddapi.security.JwtAuthenticationFilter;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.PostService;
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
		controllers = PostController.class,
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
class PostControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PostService postService;

	@Test
	void listPosts_returnsJsonArray() throws Exception {
		when(postService.findAll()).thenReturn(List.of(samplePost()));

		mockMvc.perform(get("/api/posts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Hello"))
				.andExpect(jsonPath("$[0].authorUsername").value("alice"));
	}

	@Test
	void feed_returnsJsonArray() throws Exception {
		when(postService.findFeed(nullable(Authentication.class), eq("desc")))
				.thenReturn(List.of(samplePost()));

		mockMvc.perform(get("/api/posts/feed"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Hello"));
	}

	@Test
	void getPost_returnsDto() throws Exception {
		when(postService.findById(1L)).thenReturn(samplePost());

		mockMvc.perform(get("/api/posts/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.topicName").value("Java"));
	}

	@Test
	void createPost_returnsCreated() throws Exception {
		when(postService.create(any(), nullable(Authentication.class))).thenReturn(samplePost());

		mockMvc.perform(post("/api/posts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Hello","content":"World","topicId":1}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Hello"));
	}

	private static PostDto samplePost() {
		return PostDto.builder()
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
