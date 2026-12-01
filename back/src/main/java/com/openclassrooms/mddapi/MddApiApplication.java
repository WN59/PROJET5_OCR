package com.openclassrooms.mddapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d’entrée Spring Boot de l’API MDD (Monde de Dév).
 */
@SpringBootApplication
public class MddApiApplication {

	/**
	 * Démarre l’API.
	 *
	 * @param args arguments de ligne de commande transmis à Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(MddApiApplication.class, args);
	}
}
