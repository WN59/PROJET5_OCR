package com.openclassrooms.mddapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corps JSON d’inscription.
 */
@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

	@NotBlank(message = "L'e-mail est obligatoire.")
	@Email(message = "L'e-mail n'est pas valide.")
	@Size(max = 255)
	private String email;

	@NotBlank(message = "Le nom d'utilisateur est obligatoire.")
	@Size(min = 3, max = 100, message = "Le nom d'utilisateur doit contenir entre 3 et 100 caractères.")
	private String username;

	@NotBlank(message = "Le mot de passe est obligatoire.")
	@Pattern(
			regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$",
			message = "Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial."
	)
	private String password;
}
