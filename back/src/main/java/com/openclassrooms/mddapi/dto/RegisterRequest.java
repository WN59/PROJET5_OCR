package com.openclassrooms.mddapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corps JSON d'inscription.
 */
@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

	/** Règle ORION : ≥ 8 caractères, au moins un chiffre, une minuscule, une majuscule et un caractère spécial. */
	public static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$";
	/** Message d'erreur affiché quand le mot de passe ne respecte pas {@link #PASSWORD_REGEX}. */
	public static final String PASSWORD_MESSAGE =
			"Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.";
	/** Taille maximale acceptée par BCrypt, en octets. */
	public static final int PASSWORD_MAX_BYTES = 72;
	/** Message d'erreur affiché quand le mot de passe dépasse {@link #PASSWORD_MAX_BYTES}. */
	public static final String PASSWORD_TOO_LONG_MESSAGE =
			"Le mot de passe est trop long (72 octets maximum ; un caractère accentué en compte plusieurs).";

	@NotBlank(message = "L'e-mail est obligatoire.")
	@Email(message = "L'e-mail n'est pas valide.")
	@Size(max = 255)
	private String email;

	@NotBlank(message = "Le nom d'utilisateur est obligatoire.")
	@Size(min = 3, max = 100, message = "Le nom d'utilisateur doit contenir entre 3 et 100 caractères.")
	private String username;

	@NotBlank(message = "Le mot de passe est obligatoire.")
	@Pattern(regexp = PASSWORD_REGEX, message = PASSWORD_MESSAGE)
	@MaxUtf8Bytes(value = PASSWORD_MAX_BYTES, message = PASSWORD_TOO_LONG_MESSAGE)
	private String password;
}
