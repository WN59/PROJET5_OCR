-- Données de démonstration de MDD : 4 utilisateurs, 6 thèmes, des abonnements, 10 articles et 10 commentaires.
-- Exécuté par l'image MySQL juste après 01-schema.sql, au premier démarrage seulement (volume vide).
-- Pour rejouer ce script : docker compose down -v, puis docker compose up -d (efface toutes les données).
-- Réutilisé tel quel par les tests du back (base H2), d'où une syntaxe compatible avec les deux bases.
--
-- Mot de passe de tous les comptes : Password1!
-- La colonne password_hash contient son empreinte BCrypt (jamais le mot de passe en clair).
-- Les dates sont relatives à l'instant de l'import, pour que le fil d'actualité paraisse récent.
-- Les identifiants sont générés par la base : on retrouve les lignes liées par leur nom (sous-requêtes).

-- Le fichier est en UTF-8 : sans cette ligne, le client mysql du conteneur le lirait en latin1 et abîmerait les accents.
-- La forme /*! ... */ est exécutée par MySQL et vue comme un simple commentaire par H2 (tests).
/*!40101 SET NAMES utf8mb4 */;

INSERT INTO users (email, username, password_hash, created_at) VALUES
	('alice@mdd.local', 'alice', '$2a$10$IVXet9apOtoPuz2PDEJPkucA3uy4Hclj2B4OE1apvxYL8ORFyd8L2', NOW()),
	('bob@mdd.local', 'bob', '$2a$10$IVXet9apOtoPuz2PDEJPkucA3uy4Hclj2B4OE1apvxYL8ORFyd8L2', NOW()),
	('charlie@mdd.local', 'charlie', '$2a$10$IVXet9apOtoPuz2PDEJPkucA3uy4Hclj2B4OE1apvxYL8ORFyd8L2', NOW()),
	('diana@mdd.local', 'diana', '$2a$10$IVXet9apOtoPuz2PDEJPkucA3uy4Hclj2B4OE1apvxYL8ORFyd8L2', NOW());

INSERT INTO topics (name, description) VALUES
	('Java', 'Langage, JVM, Spring et bonnes pratiques Java'),
	('Angular', 'SPA TypeScript, composants, RxJS, signals'),
	('DevOps', 'Docker, CI/CD, environnements de développement'),
	('Sécurité', 'JWT, OAuth2, bonnes pratiques API'),
	('Base de données', 'MySQL, JPA/Hibernate, modélisation'),
	('Soft skills', 'Travail en équipe, code review, communication tech');

-- Abonnements : chaque utilisateur suit une partie des thèmes.
INSERT INTO subscriptions (user_id, topic_id, created_at)
	SELECT u.id, t.id, NOW() FROM users u, topics t
	WHERE u.username = 'alice' AND t.name IN ('Java', 'Angular', 'Sécurité');
INSERT INTO subscriptions (user_id, topic_id, created_at)
	SELECT u.id, t.id, NOW() FROM users u, topics t
	WHERE u.username = 'bob' AND t.name IN ('Java', 'DevOps', 'Base de données');
INSERT INTO subscriptions (user_id, topic_id, created_at)
	SELECT u.id, t.id, NOW() FROM users u, topics t
	WHERE u.username = 'charlie' AND t.name IN ('Angular', 'Soft skills');
INSERT INTO subscriptions (user_id, topic_id, created_at)
	SELECT u.id, t.id, NOW() FROM users u, topics t
	WHERE u.username = 'diana' AND t.name <> 'Soft skills';

-- Articles, du plus ancien au plus récent.
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Démarrer une API avec Spring Boot',
		'Structurer controllers, services et repositories dès le début évite beaucoup de dette. Pense aussi à open-in-view=false et à des DTO clairs pour le front.',
		t.id, u.id, NOW() - INTERVAL '10' DAY
	FROM topics t, users u WHERE t.name = 'Java' AND u.username = 'alice';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Angular Material pour un MVP',
		'Les composants Material accélèrent un starter pédagogique. Garde une UI minimale : l''important est le parcours fonctionnel.',
		t.id, u.id, NOW() - INTERVAL '8' DAY
	FROM topics t, users u WHERE t.name = 'Angular' AND u.username = 'bob';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Docker Compose pour le local',
		'Un MySQL + phpMyAdmin en compose suffit pour le projet. N''oublie pas de recréer le volume (-v) si tu veux rejouer les données de démo.',
		t.id, u.id, NOW() - INTERVAL '7' DAY
	FROM topics t, users u WHERE t.name = 'DevOps' AND u.username = 'bob';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'JWT HS256 : ce qu''il faut retenir',
		'Secret assez long, expiration raisonnable, filtre Bearer, et BCrypt pour les mots de passe. Ne jamais logger le token.',
		t.id, u.id, NOW() - INTERVAL '5' DAY
	FROM topics t, users u WHERE t.name = 'Sécurité' AND u.username = 'diana';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Modéliser users / topics / subscriptions',
		'La contrainte unique (user_id, topic_id) évite les doubles abonnements. Les dates created_at aident pour le tri du fil d''actualité.',
		t.id, u.id, NOW() - INTERVAL '4' DAY
	FROM topics t, users u WHERE t.name = 'Base de données' AND u.username = 'charlie';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Signals Angular : state local simple',
		'Pour le MVP, signals + services HTTP suffisent. Pas besoin d''un store global tant que le domaine reste petit.',
		t.id, u.id, NOW() - INTERVAL '3' DAY
	FROM topics t, users u WHERE t.name = 'Angular' AND u.username = 'alice';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Revue de code bienveillante',
		'Une PR claire, des tests ciblés et des messages de commit utiles font gagner du temps à tout le monde.',
		t.id, u.id, NOW() - INTERVAL '2' DAY
	FROM topics t, users u WHERE t.name = 'Soft skills' AND u.username = 'charlie';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Tests WebMvcTest vs intégration',
		'WebMvcTest isole le controller ; un @DataJpaTest couvre le repository. Les deux niveaux se complètent sans ralentir trop le feedback.',
		t.id, u.id, NOW() - INTERVAL '1' DAY
	FROM topics t, users u WHERE t.name = 'Java' AND u.username = 'diana';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'CI légère pour un projet école',
		'Au minimum : build front, tests back Maven, et lint si possible. Docker n''a pas besoin d''être dans la CI pour démarrer.',
		t.id, u.id, NOW() - INTERVAL '12' HOUR
	FROM topics t, users u WHERE t.name = 'DevOps' AND u.username = 'alice';
INSERT INTO posts (title, content, topic_id, author_id, created_at)
	SELECT 'Pourquoi open-in-view=false',
		'Ça force à charger explicitement les associations nécessaires (JOIN FETCH), et évite les LazyInitializationException surprises en prod.',
		t.id, u.id, NOW() - INTERVAL '3' HOUR
	FROM topics t, users u WHERE t.name = 'Base de données' AND u.username = 'bob';

-- Commentaires (non récursifs : un commentaire répond à un article, jamais à un autre commentaire).
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Très utile, merci pour le partage !', p.id, u.id, NOW() - INTERVAL '9' DAY
	FROM posts p, users u WHERE p.title = 'Démarrer une API avec Spring Boot' AND u.username = 'bob';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Je confirme pour un MVP pédagogique.', p.id, u.id, NOW() - INTERVAL '7' DAY
	FROM posts p, users u WHERE p.title = 'Angular Material pour un MVP' AND u.username = 'alice';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Astuce : healthcheck MySQL avant de lancer Spring.', p.id, u.id, NOW() - INTERVAL '6' DAY
	FROM posts p, users u WHERE p.title = 'Docker Compose pour le local' AND u.username = 'diana';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Bon rappel sur la longueur du secret JWT.', p.id, u.id, NOW() - INTERVAL '4' DAY
	FROM posts p, users u WHERE p.title = 'JWT HS256 : ce qu''il faut retenir' AND u.username = 'alice';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'La contrainte unique m''a évité un bug de double abonnement.', p.id, u.id, NOW() - INTERVAL '3' DAY
	FROM posts p, users u WHERE p.title = 'Modéliser users / topics / subscriptions' AND u.username = 'bob';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Les signals rendent le loading/error beaucoup plus lisible.', p.id, u.id, NOW() - INTERVAL '2' DAY
	FROM posts p, users u WHERE p.title = 'Signals Angular : state local simple' AND u.username = 'charlie';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Hâte de voir ça appliqué sur les prochaines PRs.', p.id, u.id, NOW() - INTERVAL '1' DAY
	FROM posts p, users u WHERE p.title = 'Revue de code bienveillante' AND u.username = 'diana';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'WebMvcTest + mock du service = feedback ultra rapide.', p.id, u.id, NOW() - INTERVAL '20' HOUR
	FROM posts p, users u WHERE p.title = 'Tests WebMvcTest vs intégration' AND u.username = 'charlie';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'Oui, et le feed avec sort=asc/desc se teste super bien.', p.id, u.id, NOW() - INTERVAL '18' HOUR
	FROM posts p, users u WHERE p.title = 'Tests WebMvcTest vs intégration' AND u.username = 'bob';
INSERT INTO comments (content, post_id, author_id, created_at)
	SELECT 'JOIN FETCH partout où open-in-view=false, noté.', p.id, u.id, NOW() - INTERVAL '1' HOUR
	FROM posts p, users u WHERE p.title = 'Pourquoi open-in-view=false' AND u.username = 'alice';
