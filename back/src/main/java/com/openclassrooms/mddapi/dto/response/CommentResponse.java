package com.openclassrooms.mddapi.dto.response;

import com.openclassrooms.mddapi.entity.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Représentation API d'un commentaire.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {

	private Long id;
	private String content;
	private Long postId;
	private Long authorId;
	private String authorUsername;
	private Instant createdAt;

	/**
	 * Convertit une entité en DTO de sortie (auteur et article doivent être chargés).
	 *
	 * @param comment commentaire issu du repository
	 * @return le DTO prêt à être sérialisé en JSON
	 */
	public static CommentResponse fromEntity(Comment comment) {
		return CommentResponse.builder()
				.id(comment.getId())
				.content(comment.getContent())
				.postId(comment.getPost().getId())
				.authorId(comment.getAuthor().getId())
				.authorUsername(comment.getAuthor().getUsername())
				.createdAt(comment.getCreatedAt())
				.build();
	}
}
