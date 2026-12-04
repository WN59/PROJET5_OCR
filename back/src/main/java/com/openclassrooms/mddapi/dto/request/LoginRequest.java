package com.openclassrooms.mddapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corps JSON de connexion : {@code login} = e-mail ou nom d'utilisateur.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

	@NotBlank(message = "L'identifiant (e-mail ou nom d'utilisateur) est obligatoire.")
	private String login;

	@NotBlank(message = "Le mot de passe est obligatoire.")
	private String password;
}
