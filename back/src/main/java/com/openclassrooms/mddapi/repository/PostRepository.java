package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Accès JPA à la table {@code posts} (articles).
 */
public interface PostRepository extends JpaRepository<Post, Long> {

	/**
	 * Tous les articles avec auteur et thème chargés en une requête, du plus récent au plus ancien.
	 *
	 * @return les articles
	 */
	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			ORDER BY p.createdAt DESC
			""")
	List<Post> findAllWithDetails();

	/**
	 * Un article avec son auteur et son thème chargés en une requête.
	 *
	 * @param id identifiant de l'article
	 * @return l'article, ou vide s'il n'existe pas
	 */
	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.id = :id
			""")
	Optional<Post> findByIdWithDetails(@Param("id") Long id);

	/**
	 * Fil d'actualité : articles des thèmes donnés, du plus récent au plus ancien.
	 *
	 * @param topicIds thèmes suivis par l'utilisateur
	 * @return les articles
	 */
	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.topic.id IN :topicIds
			ORDER BY p.createdAt DESC
			""")
	List<Post> findByTopicIdsOrderByCreatedAtDesc(@Param("topicIds") Collection<Long> topicIds);

	/**
	 * Fil d'actualité : articles des thèmes donnés, du plus ancien au plus récent.
	 *
	 * @param topicIds thèmes suivis par l'utilisateur
	 * @return les articles
	 */
	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.topic.id IN :topicIds
			ORDER BY p.createdAt ASC
			""")
	List<Post> findByTopicIdsOrderByCreatedAtAsc(@Param("topicIds") Collection<Long> topicIds);
}
