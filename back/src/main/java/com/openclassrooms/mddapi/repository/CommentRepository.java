package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Accès JPA à la table {@code comments}.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

	/**
	 * Commentaires d'un article avec leur auteur, du plus ancien au plus récent.
	 * L'article n'a pas besoin d'être chargé : la réponse n'utilise que son identifiant.
	 *
	 * @param postId identifiant de l'article
	 * @return les commentaires
	 */
	@Query("""
			SELECT c FROM Comment c
			JOIN FETCH c.author
			WHERE c.post.id = :postId
			ORDER BY c.createdAt ASC
			""")
	List<Comment> findByPostIdWithAuthor(@Param("postId") Long postId);
}
