import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserProfile } from '../auth/auth';
import { AuthService } from '../auth/auth-service';
import { Header } from '../layout/header/header';
import { Topic } from '../topics/topic';
import { TopicService } from '../topics/topic-service';
import { apiErrorMessage } from '../shared/api-error';
import { PASSWORD_PATTERN, passwordMaxBytes } from '../auth/password';


/**
 * Profil : consultation et modification (nom, e-mail, mot de passe optionnel) et liste des
 * abonnements, avec le désabonnement (seul endroit où il est possible, selon la spécification).
 */
@Component({
  selector: 'app-profile',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Header, RouterLink, ReactiveFormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly topicsApi = inject(TopicService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder);

  protected readonly profile = signal<UserProfile | null>(null);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly busyId = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly saveError = signal<string | null>(null);
  protected readonly saveSuccess = signal(false);
  protected readonly actionError = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.pattern(PASSWORD_PATTERN), passwordMaxBytes]],
  });

  /** Charge le profil au premier affichage. */
  ngOnInit(): void {
    this.loadProfile();
  }

  /** Enregistre le profil ; un mot de passe vide conserve l'ancien. */
  protected save(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.saveError.set(null);
    this.saveSuccess.set(false);

    const raw = this.form.getRawValue();
    const payload = {
      username: raw.username.trim(),
      email: raw.email.trim(),
      ...(raw.password.trim() ? { password: raw.password } : { password: '' }),
    };

    this.auth
      .updateProfile(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.profile.set(res.user);
          this.form.patchValue({ password: '' });
          this.saving.set(false);
          this.saveSuccess.set(true);
        },
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          this.saveError.set(apiErrorMessage(err, 'Enregistrement impossible.'));
        },
      });
  }

  /**
   * Désabonne l'utilisateur du thème et le retire de la liste.
   * @param topic thème à ne plus suivre
   */
  protected unsubscribe(topic: Topic): void {
    if (this.busyId() !== null) {
      return;
    }
    this.actionError.set(null);
    this.busyId.set(topic.id);

    this.topicsApi
      .unsubscribe(topic.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.profile.update((p) =>
            p
              ? {
                  ...p,
                  subscriptions: p.subscriptions.filter((t) => t.id !== topic.id),
                }
              : p,
          );
          this.busyId.set(null);
        },
        error: (err: HttpErrorResponse) => {
          this.busyId.set(null);
          this.actionError.set(apiErrorMessage(err, 'Désabonnement impossible.'));
        },
      });
  }

  /** Charge le profil et remplit le formulaire. */
  private loadProfile(): void {
    this.auth
      .me()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.profile.set(profile);
          this.form.patchValue({
            username: profile.username,
            email: profile.email,
            password: '',
          });
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.error.set(apiErrorMessage(err, 'Impossible de charger le profil.'));
        },
      });
  }
}
