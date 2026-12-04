package com.openclassrooms.mddapi.dto.request;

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

	/**
	 * Règle ORION : au moins 8 caractères, dont un chiffre, une minuscule, une majuscule et un caractère spécial.
	 * <p>
	 * {@code [!-~]{8,72}} : uniquement des caractères ASCII imprimables (sans accent ni espace), 72 au maximum.
	 * BCrypt ne lit que 72 octets ; en ASCII, un caractère vaut un octet, donc la limite est respectée.
	 * </p>
	 */
	public static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9])[!-~]{8,72}$";
	/** Message d'erreur affiché quand le mot de passe ne respecte pas {@link #PASSWORD_REGEX}. */
	public static final String PASSWORD_MESSAGE =
			"Le mot de passe doit contenir de 8 à 72 caractères sans accent ni espace, dont une majuscule, une minuscule, un chiffre et un caractère spécial.";

	@NotBlank(message = "L'e-mail est obligatoire.")
	@Email(message = "L'e-mail n'est pas valide.")
	@Size(max = 255)
	private String email;

	@NotBlank(message = "Le nom d'utilisateur est obligatoire.")
	@Size(min = 3, max = 100, message = "Le nom d'utilisateur doit contenir entre 3 et 100 caractères.")
	private String username;

	@NotBlank(message = "Le mot de passe est obligatoire.")
	@Pattern(regexp = PASSWORD_REGEX, message = PASSWORD_MESSAGE)
	private String password;
}
