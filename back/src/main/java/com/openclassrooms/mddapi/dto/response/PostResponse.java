package com.openclassrooms.mddapi.dto.response;

import com.openclassrooms.mddapi.entity.Post;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Représentation API d'un article.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponse {

	private Long id;
	private String title;
	private String content;
	private Long topicId;
	private String topicName;
	private Long authorId;
	private String authorUsername;
	private Instant createdAt;

	/**
	 * Convertit une entité en DTO de sortie (auteur et thème doivent être chargés).
	 *
	 * @param post article issu du repository
	 * @return le DTO prêt à être sérialisé en JSON
	 */
	public static PostResponse fromEntity(Post post) {
		return PostResponse.builder()
				.id(post.getId())
				.title(post.getTitle())
				.content(post.getContent())
				.topicId(post.getTopic().getId())
				.topicName(post.getTopic().getName())
				.authorId(post.getAuthor().getId())
				.authorUsername(post.getAuthor().getUsername())
				.createdAt(post.getCreatedAt())
				.build();
	}
}
