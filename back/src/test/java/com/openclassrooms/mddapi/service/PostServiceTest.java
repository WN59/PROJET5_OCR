package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.CreatePostRequest;
import com.openclassrooms.mddapi.dto.response.PostResponse;
import com.openclassrooms.mddapi.entity.Post;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

	@Mock
	private PostRepository postRepository;
	@Mock
	private TopicRepository topicRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private SubscriptionRepository subscriptionRepository;

	private PostService postService;

	private User alice;
	private Topic java;

	@BeforeEach
	void setUp() {
		postService = new PostService(postRepository, topicRepository, userRepository, subscriptionRepository);
		alice = User.builder().id(1L).email("alice@mdd.local").username("alice").passwordHash("h").build();
		java = Topic.builder().id(3L).name("Java").description("JVM").build();
	}

	private Post post(long id) {
		return Post.builder().id(id).title("Titre " + id).content("Contenu").topic(java).author(alice)
				.createdAt(Instant.parse("2026-11-20T10:00:00Z")).build();
	}

	@Test
	void findAllMapsEveryPostToResponse() {
		when(postRepository.findAllWithDetails()).thenReturn(List.of(post(1), post(2)));

		List<PostResponse> posts = postService.findAll();

		assertThat(posts).extracting(PostResponse::getId).containsExactly(1L, 2L);
		assertThat(posts.getFirst().getTopicName()).isEqualTo("Java");
		assertThat(posts.getFirst().getAuthorUsername()).isEqualTo("alice");
	}

	@Test
	void findByIdReturnsPost() {
		when(postRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(post(1)));

		assertThat(postService.findById(1L).getTitle()).isEqualTo("Titre 1");
	}

	@Test
	void findByIdThrowsWhenMissing() {
		when(postRepository.findByIdWithDetails(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> postService.findById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Article introuvable.");
	}

	@Test
	void feedIsEmptyWithoutSubscriptions() {
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
		when(subscriptionRepository.findByUserWithTopic(alice)).thenReturn(List.of());

		assertThat(postService.findFeed(1L, "desc")).isEmpty();
		verify(postRepository, never()).findByTopicIdsOrderByCreatedAtDesc(anyCollection());
	}

	@Test
	void feedDefaultsToMostRecentFirst() {
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
		when(subscriptionRepository.findByUserWithTopic(alice))
				.thenReturn(List.of(Subscription.builder().user(alice).topic(java).build()));
		when(postRepository.findByTopicIdsOrderByCreatedAtDesc(List.of(3L))).thenReturn(List.of(post(2), post(1)));

		assertThat(postService.findFeed(1L, null)).extracting(PostResponse::getId).containsExactly(2L, 1L);
	}

	@Test
	void feedCanBeSortedOldestFirst() {
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
		when(subscriptionRepository.findByUserWithTopic(alice))
				.thenReturn(List.of(Subscription.builder().user(alice).topic(java).build()));
		when(postRepository.findByTopicIdsOrderByCreatedAtAsc(List.of(3L))).thenReturn(List.of(post(1), post(2)));

		assertThat(postService.findFeed(1L, " ASC ")).extracting(PostResponse::getId).containsExactly(1L, 2L);
	}

	@Test
	void createSetsAuthorFromConnectedUserAndTrimsFields() {
		CreatePostRequest request = new CreatePostRequest();
		request.setTitle("  Mon titre ");
		request.setContent(" Mon contenu ");
		request.setTopicId(3L);
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
		when(topicRepository.findById(3L)).thenReturn(Optional.of(java));
		when(postRepository.save(any(Post.class))).thenAnswer(inv -> {
			Post saved = inv.getArgument(0);
			saved.setId(10L);
			return saved;
		});

		PostResponse created = postService.create(request, 1L);

		ArgumentCaptor<Post> saved = ArgumentCaptor.forClass(Post.class);
		verify(postRepository).save(saved.capture());
		assertThat(saved.getValue().getTitle()).isEqualTo("Mon titre");
		assertThat(saved.getValue().getContent()).isEqualTo("Mon contenu");
		assertThat(saved.getValue().getAuthor()).isSameAs(alice);
		assertThat(created.getId()).isEqualTo(10L);
		assertThat(created.getAuthorUsername()).isEqualTo("alice");
		assertThat(created.getTopicName()).isEqualTo("Java");
	}

	@Test
	void createRejectsUnknownTopic() {
		CreatePostRequest request = new CreatePostRequest();
		request.setTitle("T");
		request.setContent("C");
		request.setTopicId(42L);
		when(userRepository.getReferenceById(1L)).thenReturn(alice);
		when(topicRepository.findById(42L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> postService.create(request, 1L)).isInstanceOf(ResourceNotFoundException.class);
		verify(postRepository, never()).save(any());
	}
}
