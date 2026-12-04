package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.repository.TopicRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {

	@Mock
	private TopicRepository topicRepository;

	@InjectMocks
	private TopicService topicService;

	@Test
	void mapsTopicsToDtos() {
		when(topicRepository.findAll()).thenReturn(List.of(
				Topic.builder().id(1L).name("Java").description("JVM").build(),
				Topic.builder().id(2L).name("Angular").description("SPA").build()));

		List<TopicResponse> topics = topicService.findAll();

		assertThat(topics).extracting(TopicResponse::getName).containsExactly("Java", "Angular");
		assertThat(topics.getFirst().getDescription()).isEqualTo("JVM");
	}

	@Test
	void returnsEmptyListWhenNoTopic() {
		when(topicRepository.findAll()).thenReturn(List.of());

		assertThat(topicService.findAll()).isEmpty();
	}
}
