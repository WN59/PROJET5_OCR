package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès JPA à la table {@code subscriptions} (abonnements thèmes).
 */
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

	/**
	 * Abonnements d'un utilisateur ; les thèmes sont chargés dans la même requête
	 * (évite un SELECT par abonnement : problème N+1).
	 *
	 * @param user utilisateur
	 * @return ses abonnements
	 */
	@Query("""
			SELECT s FROM Subscription s
			JOIN FETCH s.topic
			WHERE s.user = :user
			""")
	List<Subscription> findByUserWithTopic(@Param("user") User user);

	/**
	 * L'abonnement d'un utilisateur à un thème.
	 *
	 * @param user utilisateur
	 * @param topic thème
	 * @return l'abonnement, ou vide si l'utilisateur ne suit pas ce thème
	 */
	Optional<Subscription> findByUserAndTopic(User user, Topic topic);

	/**
	 * Indique si l'utilisateur suit déjà ce thème.
	 *
	 * @param user utilisateur
	 * @param topic thème
	 * @return {@code true} s'il est abonné
	 */
	boolean existsByUserAndTopic(User user, Topic topic);
}
