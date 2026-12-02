package com.openclassrooms.mddapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Mise à jour du profil : username + e-mail obligatoires, mot de passe optionnel.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateProfileRequest {

	@NotBlank(message = "L'e-mail est obligatoire.")
	@Email(message = "L'e-mail n'est pas valide.")
	@Size(max = 255)
	private String email;

	@NotBlank(message = "Le nom d'utilisateur est obligatoire.")
	@Size(min = 3, max = 100, message = "Le nom d'utilisateur doit contenir entre 3 et 100 caractères.")
	private String username;

	/** Si vide ou null, le mot de passe actuel est conservé ; sinon même règle qu'à l'inscription. */
	@MaxUtf8Bytes(value = RegisterRequest.PASSWORD_MAX_BYTES, message = RegisterRequest.PASSWORD_TOO_LONG_MESSAGE)
	@Pattern(regexp = "^$|" + RegisterRequest.PASSWORD_REGEX, message = RegisterRequest.PASSWORD_MESSAGE)
	private String password;
}
