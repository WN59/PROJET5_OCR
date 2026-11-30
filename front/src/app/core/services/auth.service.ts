import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AuthResponse,
  LoginPayload,
  RegisterPayload,
  UpdateProfilePayload,
  UserProfile,
} from '../models/auth.model';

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

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/register`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/login`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  me(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${this.baseUrl}/me`).pipe(
      tap((profile) => this.userSignal.set(profile)),
    );
  }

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

  private persist(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    this.tokenSignal.set(res.token);
    this.userSignal.set(res.user);
  }

  private readToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }
}
