-- Schéma de la base MDD (MySQL 8.4).
-- Exécuté automatiquement par l'image MySQL au premier démarrage du conteneur (volume vide).
-- Hibernate ne crée plus les tables : il vérifie seulement au démarrage de l'API
-- qu'elles correspondent aux entités (spring.jpa.hibernate.ddl-auto=validate).

CREATE TABLE users (
	id            BIGINT       NOT NULL AUTO_INCREMENT,
	email         VARCHAR(255) NOT NULL,
	username      VARCHAR(100) NOT NULL,
	password_hash VARCHAR(255) NOT NULL,
	created_at    DATETIME(6)  NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT uk_users_email UNIQUE (email),
	CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE topics (
	id          BIGINT       NOT NULL AUTO_INCREMENT,
	name        VARCHAR(100) NOT NULL,
	description VARCHAR(500) NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT uk_topics_name UNIQUE (name)
);

-- Un utilisateur ne peut pas s'abonner deux fois au même thème.
CREATE TABLE subscriptions (
	id         BIGINT      NOT NULL AUTO_INCREMENT,
	user_id    BIGINT      NOT NULL,
	topic_id   BIGINT      NOT NULL,
	created_at DATETIME(6) NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT uk_subscriptions_user_topic UNIQUE (user_id, topic_id),
	CONSTRAINT fk_subscriptions_user FOREIGN KEY (user_id) REFERENCES users (id),
	CONSTRAINT fk_subscriptions_topic FOREIGN KEY (topic_id) REFERENCES topics (id)
);

CREATE TABLE posts (
	id         BIGINT       NOT NULL AUTO_INCREMENT,
	title      VARCHAR(200) NOT NULL,
	content    TEXT         NOT NULL,
	topic_id   BIGINT       NOT NULL,
	author_id  BIGINT       NOT NULL,
	created_at DATETIME(6)  NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT fk_posts_topic FOREIGN KEY (topic_id) REFERENCES topics (id),
	CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE comments (
	id         BIGINT      NOT NULL AUTO_INCREMENT,
	content    TEXT        NOT NULL,
	post_id    BIGINT      NOT NULL,
	author_id  BIGINT      NOT NULL,
	created_at DATETIME(6) NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT fk_comments_post FOREIGN KEY (post_id) REFERENCES posts (id),
	CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users (id)
);
