package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ConflictException;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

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
	private Authentication auth;

	@BeforeEach
	void setUp() {
		subscriptionService = new SubscriptionService(subscriptionRepository, topicRepository,
				new CurrentUserService(userRepository));
		alice = User.builder().id(1L).username("alice").passwordHash("h").build();
		java = Topic.builder().id(3L).name("Java").description("JVM").build();
		MddUserDetails details = new MddUserDetails(alice);
		auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
		when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
	}

	@Test
	void subscribingTwiceIsAConflict() {
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.existsByUserAndTopic(alice, java)).thenReturn(true);

		assertThatThrownBy(() -> subscriptionService.subscribe(3L, auth)).isInstanceOf(ConflictException.class);
		verify(subscriptionRepository, never()).save(any());
	}

	@Test
	void subscribingToUnknownTopicFails() {
		when(topicRepository.findById(42L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> subscriptionService.subscribe(42L, auth))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void unsubscribeDeletesTheSubscription() {
		Subscription subscription = Subscription.builder().id(9L).user(alice).topic(java).build();
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.findByUserAndTopic(alice, java)).thenReturn(Optional.of(subscription));

		subscriptionService.unsubscribe(3L, auth);

		verify(subscriptionRepository).delete(subscription);
	}

	@Test
	void unsubscribeWithoutSubscriptionFails() {
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(subscriptionRepository.findByUserAndTopic(alice, java)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> subscriptionService.unsubscribe(3L, auth))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(subscriptionRepository, never()).delete(any());
	}
}
