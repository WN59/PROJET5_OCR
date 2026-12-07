package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.request.CreateCommentRequest;
import com.openclassrooms.mddapi.dto.response.CommentResponse;
import com.openclassrooms.mddapi.entity.Comment;
import com.openclassrooms.mddapi.entity.Post;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.exception.ResourceNotFoundException;
import com.openclassrooms.mddapi.repository.CommentRepository;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import com.openclassrooms.mddapi.security.MddUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

	@Mock
	private CommentRepository commentRepository;
	@Mock
	private PostRepository postRepository;
	@Mock
	private UserRepository userRepository;

	private CommentService commentService;

	private User bob;
	private Post post;
	private Authentication auth;

	@BeforeEach
	void setUp() {
		commentService = new CommentService(commentRepository, postRepository, new CurrentUserService(userRepository));
		bob = User.builder().id(2L).email("bob@mdd.local").username("bob").passwordHash("h").build();
		User alice = User.builder().id(1L).username("alice").build();
		Topic java = Topic.builder().id(3L).name("Java").build();
		post = Post.builder().id(7L).title("T").content("C").topic(java).author(alice).build();
		MddUserDetails details = new MddUserDetails(bob);
		auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
	}

	@Test
	void listsCommentsOfExistingPost() {
		Comment comment = Comment.builder().id(1L).content("Bravo").post(post).author(bob)
				.createdAt(Instant.parse("2026-11-21T08:00:00Z")).build();
		when(postRepository.existsById(7L)).thenReturn(true);
		when(commentRepository.findByPostIdWithAuthor(7L)).thenReturn(List.of(comment));

		List<CommentResponse> comments = commentService.findByPostId(7L);

		assertThat(comments).singleElement().satisfies(c -> {
			assertThat(c.getContent()).isEqualTo("Bravo");
			assertThat(c.getAuthorUsername()).isEqualTo("bob");
			assertThat(c.getPostId()).isEqualTo(7L);
		});
	}

	@Test
	void listingCommentsOfUnknownPostFails() {
		when(postRepository.existsById(99L)).thenReturn(false);

		assertThatThrownBy(() -> commentService.findByPostId(99L)).isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void createSetsAuthorAndPostAutomatically() {
		CreateCommentRequest request = new CreateCommentRequest();
		request.setContent("  Merci ! ");
		when(postRepository.findById(7L)).thenReturn(Optional.of(post));
		when(userRepository.findById(2L)).thenReturn(Optional.of(bob));
		when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> {
			Comment saved = inv.getArgument(0);
			saved.setId(11L);
			return saved;
		});

		CommentResponse created = commentService.create(7L, request, auth);

		ArgumentCaptor<Comment> saved = ArgumentCaptor.forClass(Comment.class);
		verify(commentRepository).save(saved.capture());
		assertThat(saved.getValue().getContent()).isEqualTo("Merci !");
		assertThat(saved.getValue().getAuthor()).isSameAs(bob);
		assertThat(saved.getValue().getPost()).isSameAs(post);
		assertThat(created.getId()).isEqualTo(11L);
		assertThat(created.getAuthorUsername()).isEqualTo("bob");
		assertThat(created.getPostId()).isEqualTo(post.getId());
	}

	@Test
	void createOnUnknownPostFails() {
		CreateCommentRequest request = new CreateCommentRequest();
		request.setContent("Merci");
		when(postRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> commentService.create(99L, request, auth))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(commentRepository, never()).save(any());
	}
}
