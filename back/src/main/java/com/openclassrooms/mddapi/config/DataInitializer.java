package com.openclassrooms.mddapi.config;

import com.openclassrooms.mddapi.entity.Comment;
import com.openclassrooms.mddapi.entity.Post;
import com.openclassrooms.mddapi.entity.Subscription;
import com.openclassrooms.mddapi.entity.Topic;
import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.repository.CommentRepository;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.SubscriptionRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Initialise des données de démo au premier démarrage (base vide).
 * <p>
 * Idempotent : si des users existent déjà, le seed est ignoré
 * (recréer le volume Docker MySQL pour rejouer le seed).
 * </p>
 */
@Configuration
public class DataInitializer {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	/** Mot de passe de démo pour tous les users seed : Password1! */
	public static final String DEMO_PASSWORD = "Password1!";

	/**
	 * Insère au démarrage 4 utilisateurs, 6 thèmes, leurs abonnements, 10 articles et 10 commentaires,
	 * uniquement si la table des utilisateurs est vide.
	 *
	 * @param userRepository utilisateurs
	 * @param topicRepository thèmes
	 * @param subscriptionRepository abonnements
	 * @param postRepository articles
	 * @param commentRepository commentaires
	 * @param passwordEncoder hachage du mot de passe de démonstration
	 * @return la tâche exécutée au démarrage
	 */
	@Bean
	CommandLineRunner seedDatabase(
			UserRepository userRepository,
			TopicRepository topicRepository,
			SubscriptionRepository subscriptionRepository,
			PostRepository postRepository,
			CommentRepository commentRepository,
			PasswordEncoder passwordEncoder
	) {
		return args -> {
			if (userRepository.count() > 0) {
				log.info("Seed ignoré : la base contient déjà des utilisateurs");
				return;
			}

			String hash = passwordEncoder.encode(DEMO_PASSWORD);
			Instant now = Instant.now();

			User alice = userRepository.save(User.builder()
					.email("alice@mdd.local")
					.username("alice")
					.passwordHash(hash)
					.build());
			User bob = userRepository.save(User.builder()
					.email("bob@mdd.local")
					.username("bob")
					.passwordHash(hash)
					.build());
			User charlie = userRepository.save(User.builder()
					.email("charlie@mdd.local")
					.username("charlie")
					.passwordHash(hash)
					.build());
			User diana = userRepository.save(User.builder()
					.email("diana@mdd.local")
					.username("diana")
					.passwordHash(hash)
					.build());

			Topic java = topicRepository.save(Topic.builder()
					.name("Java")
					.description("Langage, JVM, Spring et bonnes pratiques Java")
					.build());
			Topic angular = topicRepository.save(Topic.builder()
					.name("Angular")
					.description("SPA TypeScript, composants, RxJS, signals")
					.build());
			Topic devops = topicRepository.save(Topic.builder()
					.name("DevOps")
					.description("Docker, CI/CD, environnements de développement")
					.build());
			Topic security = topicRepository.save(Topic.builder()
					.name("Sécurité")
					.description("JWT, OAuth2, bonnes pratiques API")
					.build());
			Topic database = topicRepository.save(Topic.builder()
					.name("Base de données")
					.description("MySQL, JPA/Hibernate, modélisation")
					.build());
			Topic softskills = topicRepository.save(Topic.builder()
					.name("Soft skills")
					.description("Travail en équipe, code review, communication tech")
					.build());

			// alice : Java + Angular + Sécurité
			subscriptionRepository.save(Subscription.builder().user(alice).topic(java).build());
			subscriptionRepository.save(Subscription.builder().user(alice).topic(angular).build());
			subscriptionRepository.save(Subscription.builder().user(alice).topic(security).build());
			// bob : Java + DevOps + BDD
			subscriptionRepository.save(Subscription.builder().user(bob).topic(java).build());
			subscriptionRepository.save(Subscription.builder().user(bob).topic(devops).build());
			subscriptionRepository.save(Subscription.builder().user(bob).topic(database).build());
			// charlie : Angular + Soft skills
			subscriptionRepository.save(Subscription.builder().user(charlie).topic(angular).build());
			subscriptionRepository.save(Subscription.builder().user(charlie).topic(softskills).build());
			// diana : tout sauf soft skills
			subscriptionRepository.save(Subscription.builder().user(diana).topic(java).build());
			subscriptionRepository.save(Subscription.builder().user(diana).topic(angular).build());
			subscriptionRepository.save(Subscription.builder().user(diana).topic(devops).build());
			subscriptionRepository.save(Subscription.builder().user(diana).topic(security).build());
			subscriptionRepository.save(Subscription.builder().user(diana).topic(database).build());

			Post p1 = postRepository.save(Post.builder()
					.title("Démarrer une API avec Spring Boot")
					.content("""
							Structurer controllers, services et repositories dès le début évite beaucoup de dette.
							Pense aussi à open-in-view=false et à des DTO clairs pour le front.
							""")
					.topic(java)
					.author(alice)
					.createdAt(now.minus(10, ChronoUnit.DAYS))
					.build());
			Post p2 = postRepository.save(Post.builder()
					.title("Angular Material pour un MVP")
					.content("""
							Les composants Material accélèrent un starter pédagogique.
							Garde une UI minimale : l'important est le parcours fonctionnel.
							""")
					.topic(angular)
					.author(bob)
					.createdAt(now.minus(8, ChronoUnit.DAYS))
					.build());
			Post p3 = postRepository.save(Post.builder()
					.title("Docker Compose pour le local")
					.content("""
							Un MySQL + phpMyAdmin en compose suffit pour le projet.
							N'oublie pas de recréer le volume (-v) si tu veux rejouer le seed.
							""")
					.topic(devops)
					.author(bob)
					.createdAt(now.minus(7, ChronoUnit.DAYS))
					.build());
			Post p4 = postRepository.save(Post.builder()
					.title("JWT HS256 : ce qu'il faut retenir")
					.content("""
							Secret assez long, expiration raisonnable, filtre Bearer, et BCrypt pour les mots de passe.
							Ne jamais logger le token.
							""")
					.topic(security)
					.author(diana)
					.createdAt(now.minus(5, ChronoUnit.DAYS))
					.build());
			Post p5 = postRepository.save(Post.builder()
					.title("Modéliser users / topics / subscriptions")
					.content("""
							La contrainte unique (user_id, topic_id) évite les doubles abonnements.
							Les dates created_at aident pour le tri du fil d'actualité.
							""")
					.topic(database)
					.author(charlie)
					.createdAt(now.minus(4, ChronoUnit.DAYS))
					.build());
			Post p6 = postRepository.save(Post.builder()
					.title("Signals Angular : state local simple")
					.content("""
							Pour le MVP, signals + services HTTP suffisent.
							Pas besoin d'un store global tant que le domaine reste petit.
							""")
					.topic(angular)
					.author(alice)
					.createdAt(now.minus(3, ChronoUnit.DAYS))
					.build());
			Post p7 = postRepository.save(Post.builder()
					.title("Revue de code bienveillante")
					.content("""
							Une PR claire, des tests ciblés et des messages de commit utiles
							font gagner du temps à tout le monde.
							""")
					.topic(softskills)
					.author(charlie)
					.createdAt(now.minus(2, ChronoUnit.DAYS))
					.build());
			Post p8 = postRepository.save(Post.builder()
					.title("Tests WebMvcTest vs intégration")
					.content("""
							WebMvcTest isole le controller ; un @DataJpaTest couvre le repository.
							Les deux niveaux se complètent sans ralentir trop le feedback.
							""")
					.topic(java)
					.author(diana)
					.createdAt(now.minus(1, ChronoUnit.DAYS))
					.build());
			Post p9 = postRepository.save(Post.builder()
					.title("CI légère pour un projet école")
					.content("""
							Au minimum : build front, tests back Maven, et lint si possible.
							Docker n'a pas besoin d'être dans la CI pour démarrer.
							""")
					.topic(devops)
					.author(alice)
					.createdAt(now.minus(12, ChronoUnit.HOURS))
					.build());
			Post p10 = postRepository.save(Post.builder()
					.title("Pourquoi open-in-view=false")
					.content("""
							Ça force à charger explicitement les associations nécessaires (JOIN FETCH),
							et évite les LazyInitializationException surprises en prod.
							""")
					.topic(database)
					.author(bob)
					.createdAt(now.minus(3, ChronoUnit.HOURS))
					.build());

			commentRepository.save(Comment.builder()
					.content("Très utile, merci pour le partage !")
					.post(p1)
					.author(bob)
					.createdAt(now.minus(9, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Je confirme pour un MVP pédagogique.")
					.post(p2)
					.author(alice)
					.createdAt(now.minus(7, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Astuce : healthcheck MySQL avant de lancer Spring.")
					.post(p3)
					.author(diana)
					.createdAt(now.minus(6, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Bon rappel sur la longueur du secret JWT.")
					.post(p4)
					.author(alice)
					.createdAt(now.minus(4, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("La contrainte unique m'a évité un bug de double subscribe.")
					.post(p5)
					.author(bob)
					.createdAt(now.minus(3, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Les signals rendent le loading/error beaucoup plus lisible.")
					.post(p6)
					.author(charlie)
					.createdAt(now.minus(2, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Hâte de voir ça appliqué sur les prochaines PRs.")
					.post(p7)
					.author(diana)
					.createdAt(now.minus(1, ChronoUnit.DAYS))
					.build());
			commentRepository.save(Comment.builder()
					.content("WebMvcTest + mock du service = feedback ultra rapide.")
					.post(p8)
					.author(charlie)
					.createdAt(now.minus(20, ChronoUnit.HOURS))
					.build());
			commentRepository.save(Comment.builder()
					.content("Oui, et le feed avec sort=asc/desc se teste super bien.")
					.post(p8)
					.author(bob)
					.createdAt(now.minus(18, ChronoUnit.HOURS))
					.build());
			commentRepository.save(Comment.builder()
					.content("JOIN FETCH partout où open-in-view=false, noté.")
					.post(p10)
					.author(alice)
					.createdAt(now.minus(1, ChronoUnit.HOURS))
					.build());

			log.info(
					"Seed OK — users: alice/bob/charlie/diana — pwd: {} — topics: 6 — posts: 10 — comments: 10",
					DEMO_PASSWORD
			);
		};
	}
}
