package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.response.TopicResponse;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Abonnement de bout en bout sur une base H2 réelle : vérifie que la ligne est bien enregistrée.
 * Les cas d'erreur sont testés en isolation dans {@link SubscriptionServiceTest}.
 * Les données de démo ne sont pas chargées ici ({@code spring.sql.init.mode=never}) : le test crée ses propres lignes.
 */
@DataJpaTest(properties = "spring.sql.init.mode=never")
@Import({SubscriptionService.class, CurrentUserService.class})
@TestPropertySource(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.open-in-view=false"
})
class SubscriptionServiceJpaTest {

	@Autowired
	private SubscriptionService subscriptionService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private TopicRepository topicRepository;

	@Autowired
	private SubscriptionRepository subscriptionRepository;

	private User user;
	private Topic topic;

	@BeforeEach
	void setUp() {
		user = userRepository.save(User.builder()
				.email("test@mdd.local")
				.username("tester")
				.passwordHash(new BCryptPasswordEncoder().encode("Password1!"))
				.build());
		topic = topicRepository.save(Topic.builder()
				.name("DevOps")
				.description("CI/CD")
				.build());
	}

	@Test
	void subscribe_createsSubscription() {
		var auth = new UsernamePasswordAuthenticationToken(
				new MddUserDetails(user),
				null,
				new MddUserDetails(user).getAuthorities()
		);

		TopicResponse dto = subscriptionService.subscribe(topic.getId(), auth);

		assertThat(dto.getId()).isEqualTo(topic.getId());
		assertThat(subscriptionRepository.existsByUserAndTopic(user, topic)).isTrue();
	}
}
