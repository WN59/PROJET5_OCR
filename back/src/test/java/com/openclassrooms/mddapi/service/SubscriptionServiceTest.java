package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ConflictException;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Cas d'erreur et désabonnement ; le cas nominal d'abonnement est couvert en base par {@link SubscriptionServiceJpaTest}.
 */
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

	@Mock
	private SubscriptionRepository subscriptionRepository;
	@Mock
	private TopicRepository topicRepository;
	@Mock
	private UserRepository userRepository;

	private SubscriptionService subscriptionService;

	private User alice;
	private Topic java;

	@BeforeEach
	void setUp() {
		subscriptionService = new SubscriptionService(subscriptionRepository, topicRepository, userRepository);
		alice = User.builder().id(1L).username("alice").passwordHash("h").build();
		java = Topic.builder().id(3L).name("Java").description("JVM").build();
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
	}

	@Test
	void subscribingTwiceIsAConflict() {
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.existsByUserAndTopic(alice, java)).thenReturn(true);

		assertThatThrownBy(() -> subscriptionService.subscribe(3L, 1L)).isInstanceOf(ConflictException.class);
		verify(subscriptionRepository, never()).save(any());
	}

	@Test
	void subscribingToUnknownTopicFails() {
		when(topicRepository.findById(42L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> subscriptionService.subscribe(42L, 1L))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void unsubscribeDeletesTheSubscription() {
		Subscription subscription = Subscription.builder().id(9L).user(alice).topic(java).build();
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.findByUserAndTopic(alice, java)).thenReturn(Optional.of(subscription));

		subscriptionService.unsubscribe(3L, 1L);

		verify(subscriptionRepository).delete(subscription);
	}

	@Test
	void unsubscribeWithoutSubscriptionFails() {
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.findByUserAndTopic(alice, java)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> subscriptionService.unsubscribe(3L, 1L))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(subscriptionRepository, never()).delete(any());
	}
}
