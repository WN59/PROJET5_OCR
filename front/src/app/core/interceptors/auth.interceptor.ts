import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * Ajoute {@code Authorization: Bearer <jwt>} et purge la session sur 401 API
 * (token expiré / invalide), hors login & register.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token();

  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authReq).pipe(
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse && err.status === 401) {
        const url = req.url;
        const isAuthCall =
          url.includes('/auth/login') || url.includes('/auth/register');
        if (!isAuthCall && auth.isLoggedIn()) {
          auth.clearSession();
          void router.navigateByUrl('/login');
        }
      }
      return throwError(() => err);
    }),
  );
};
