package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.security.JsonAuthEntryPoint;
import com.openclassrooms.mddapi.security.JwtService;
import com.openclassrooms.mddapi.security.MddUserDetails;
import com.openclassrooms.mddapi.security.MddUserDetailsService;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.SubscriptionService;
import com.openclassrooms.mddapi.service.TopicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de tranche web ({@code @WebMvcTest}) : HTTP → {@link TopicController}.
 */
@WebMvcTest(TopicController.class)
// Vraie configuration de sécurité, filtres actifs : with(user(ALICE)) authentifie la requête
// et @AuthenticationPrincipal transmet cet utilisateur au contrôleur.
@Import({SecurityConfig.class, JsonAuthEntryPoint.class})
class TopicControllerTest {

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
	private TopicService topicService;

	@MockitoBean
	private SubscriptionService subscriptionService;

	@Test
	void listTopics_returnsJsonArray() throws Exception {
		when(topicService.findAll()).thenReturn(List.of(
				TopicResponse.builder().id(1L).name("Java").description("JVM").build()
		));

		mockMvc.perform(get("/api/topics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Java"))
				.andExpect(jsonPath("$[0].description").value("JVM"));
	}

	@Test
	void subscribe_returnsCreatedTopic() throws Exception {
		when(subscriptionService.subscribe(1L, 1L))
				.thenReturn(TopicResponse.builder().id(1L).name("Java").description("JVM").build());

		mockMvc.perform(post("/api/topics/1/subscribe").with(user(ALICE)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Java"));
	}

	@Test
	void unsubscribe_returnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/topics/1/subscribe").with(user(ALICE)))
				.andExpect(status().isNoContent());

		verify(subscriptionService).unsubscribe(1L, 1L);
	}
}
