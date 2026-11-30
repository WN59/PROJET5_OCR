package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
