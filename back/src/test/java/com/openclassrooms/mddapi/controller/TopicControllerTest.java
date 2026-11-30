package com.openclassrooms.mddapi.controller;

import com.openclassrooms.mddapi.dto.TopicDto;
import com.openclassrooms.mddapi.security.JwtAuthenticationFilter;
import com.openclassrooms.mddapi.security.SecurityConfig;
import com.openclassrooms.mddapi.service.TopicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de tranche web ({@code @WebMvcTest}) : HTTP → {@link TopicController}.
 * Le {@link TopicService} est mocké (pas de MySQL dans ce test).
 */
@WebMvcTest(
		controllers = TopicController.class,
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
class TopicControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TopicService topicService;

	@Test
	void listTopics_returnsJsonArray() throws Exception {
		when(topicService.findAll()).thenReturn(List.of(
				TopicDto.builder().id(1L).name("Java").description("JVM").build()
		));

		mockMvc.perform(get("/api/topics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Java"))
				.andExpect(jsonPath("$[0].description").value("JVM"));
	}
}
