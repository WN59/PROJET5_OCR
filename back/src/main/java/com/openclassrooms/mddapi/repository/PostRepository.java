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

	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			ORDER BY p.createdAt DESC
			""")
	List<Post> findAllWithDetails();

	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.id = :id
			""")
	Optional<Post> findByIdWithDetails(@Param("id") Long id);

	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.topic.id IN :topicIds
			ORDER BY p.createdAt DESC
			""")
	List<Post> findByTopicIdsOrderByCreatedAtDesc(@Param("topicIds") Collection<Long> topicIds);

	@Query("""
			SELECT p FROM Post p
			JOIN FETCH p.author
			JOIN FETCH p.topic
			WHERE p.topic.id IN :topicIds
			ORDER BY p.createdAt ASC
			""")
	List<Post> findByTopicIdsOrderByCreatedAtAsc(@Param("topicIds") Collection<Long> topicIds);
}
