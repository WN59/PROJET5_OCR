package com.openclassrooms.mddapi.repository;

import com.openclassrooms.mddapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Accès JPA à la table {@code users} (auth / profil).
 */
public interface UserRepository extends JpaRepository<User, Long> {

	/**
	 * Recherche par e-mail (stocké en minuscules).
	 *
	 * @param email e-mail en minuscules
	 * @return l'utilisateur, ou vide
	 */
	Optional<User> findByEmail(String email);

	/**
	 * Recherche par nom d'utilisateur (sensible à la casse).
	 *
	 * @param username nom d'utilisateur
	 * @return l'utilisateur, ou vide
	 */
	Optional<User> findByUsername(String username);

	/**
	 * Indique si l'e-mail est déjà utilisé.
	 *
	 * @param email e-mail en minuscules
	 * @return {@code true} s'il existe un compte avec cet e-mail
	 */
	boolean existsByEmail(String email);

	/**
	 * Indique si le nom d'utilisateur est déjà utilisé.
	 *
	 * @param username nom d'utilisateur
	 * @return {@code true} s'il existe un compte avec ce nom
	 */
	boolean existsByUsername(String username);
}
