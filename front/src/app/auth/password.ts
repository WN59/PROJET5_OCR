import { ValidatorFn } from '@angular/forms';

/**
 * Règle ORION (identique au back) : ≥ 8 caractères, au moins un chiffre,
 * une minuscule, une majuscule et un caractère spécial.
 * `Validators.pattern` ignore les valeurs vides : le champ reste optionnel sur le profil.
 */
export const PASSWORD_PATTERN = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$/;

/** Taille maximale acceptée par BCrypt côté back, en octets (un caractère accentué en compte plusieurs). */
const PASSWORD_MAX_BYTES = 72;

/** Refuse un mot de passe trop long avec l'erreur `passwordTooLong`. */
export const passwordMaxBytes: ValidatorFn = (control) =>
  new TextEncoder().encode(control.value ?? '').length > PASSWORD_MAX_BYTES
    ? { passwordTooLong: true }
    : null;
