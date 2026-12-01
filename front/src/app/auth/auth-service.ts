import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AuthResponse,
  LoginPayload,
  RegisterPayload,
  UpdateProfilePayload,
  UserProfile,
} from './auth';

const TOKEN_KEY = 'mdd_jwt';

/**
 * Auth JWT : inscription, connexion, profil, persistance localStorage.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly baseUrl = `${environment.apiUrl}/auth`;

  private readonly tokenSignal = signal<string | null>(this.readToken());
  private readonly userSignal = signal<UserProfile | null>(null);

  readonly token = this.tokenSignal.asReadonly();
  readonly user = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.tokenSignal());

  /**
   * Crée un compte puis ouvre la session.
   * @param payload e-mail, nom d’utilisateur et mot de passe
   * @returns la réponse de l’API (jeton et profil)
   */
  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/register`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  /**
   * Connecte l’utilisateur et conserve le jeton dans le navigateur.
   * @param payload e-mail ou nom d’utilisateur, et mot de passe
   * @returns la réponse de l’API (jeton et profil)
   */
  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/login`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  /**
   * Recharge le profil de l’utilisateur connecté et met à jour l’état partagé.
   * @returns le profil avec ses abonnements
   */
  me(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${this.baseUrl}/me`).pipe(
      tap((profile) => this.userSignal.set(profile)),
    );
  }

  /**
   * Modifie le profil et remplace le jeton par celui renvoyé (le nom d’utilisateur y figure).
   * @param payload nouvelles valeurs ; mot de passe vide = inchangé
   * @returns la réponse de l’API (nouveau jeton et profil)
   */
  updateProfile(payload: UpdateProfilePayload): Observable<AuthResponse> {
    return this.http
      .put<AuthResponse>(`${this.baseUrl}/me`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  /** Efface le JWT et l’état utilisateur (sans navigation). */
  clearSession(): void {
    localStorage.removeItem(TOKEN_KEY);
    this.tokenSignal.set(null);
    this.userSignal.set(null);
  }

  /** Déconnecte l’utilisateur et le renvoie à l’accueil. */
  logout(): void {
    this.clearSession();
    void this.router.navigateByUrl('/');
  }

  /** Restaure le profil si un JWT est déjà stocké (persistance entre sessions). */
  restoreSession(): void {
    if (!this.tokenSignal()) {
      return;
    }
    this.me().subscribe({
      error: () => this.logout(),
    });
  }

  /** Conserve le jeton (localStorage) et met à jour l’état de session. */
  private persist(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    this.tokenSignal.set(res.token);
    this.userSignal.set(res.user);
  }

  /** Lit le jeton conservé lors d’une visite précédente. */
  private readToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }
}
