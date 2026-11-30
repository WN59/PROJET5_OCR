/**
 * Règle ORION (identique au back) : ≥ 8 caractères, au moins un chiffre,
 * une minuscule, une majuscule et un caractère spécial.
 * `Validators.pattern` ignore les valeurs vides : le champ reste optionnel sur le profil.
 */
export const PASSWORD_PATTERN = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$/;
