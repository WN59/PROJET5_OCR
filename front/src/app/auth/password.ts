/**
 * Règle ORION (identique au back, `RegisterRequest.PASSWORD_REGEX`) : de 8 à 72 caractères ASCII
 * (sans accent ni espace), dont un chiffre, une minuscule, une majuscule et un caractère spécial.
 * 72 est la limite de BCrypt côté back (72 octets, soit 72 caractères ASCII).
 * `Validators.pattern` ignore les valeurs vides : le champ reste optionnel sur le profil.
 */
export const PASSWORD_PATTERN = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9])[!-~]{8,72}$/;
