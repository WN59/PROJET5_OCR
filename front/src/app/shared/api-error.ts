import { HttpErrorResponse } from '@angular/common/http';

/**
 * Message lisible d'une erreur HTTP : le `message` du corps `ErrorResponse` renvoyé par l'API
 * s'il existe, sinon le message de repli fourni par l'écran.
 */
export function apiErrorMessage(err: unknown, fallback: string): string {
  if (err instanceof HttpErrorResponse && typeof err.error?.message === 'string') {
    return err.error.message;
  }
  return fallback;
}
