package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès JPA à la table {@code comments}.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

	/**
	 * Commentaires d’un article avec leur auteur, du plus ancien au plus récent.
	 *
	 * @param postId identifiant de l’article
	 * @return les commentaires
	 */
	@Query("""
			SELECT c FROM Comment c
			JOIN FETCH c.author
			JOIN FETCH c.post
			WHERE c.post.id = :postId
			ORDER BY c.createdAt ASC
			""")
	List<Comment> findByPostIdWithAuthor(@Param("postId") Long postId);

	/**
	 * Un commentaire avec son auteur et son article chargés en une requête.
	 *
	 * @param id identifiant du commentaire
	 * @return le commentaire, ou vide s’il n’existe pas
	 */
	@Query("""
			SELECT c FROM Comment c
			JOIN FETCH c.author
			JOIN FETCH c.post
			WHERE c.id = :id
			""")
	Optional<Comment> findByIdWithDetails(@Param("id") Long id);
}
