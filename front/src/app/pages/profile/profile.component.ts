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
import { HeaderComponent } from '../../core/layout/header/header.component';
import { UserProfile } from '../../core/models/auth.model';
import { Topic } from '../../core/models/topic.model';
import { AuthService } from '../../core/services/auth.service';
import { TopicService } from '../../core/services/topic.service';

/** Vide autorisé (pas de changement) ; sinon règles ORION. */
const PASSWORD_PATTERN =
  /^$|^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$/;

@Component({
  selector: 'app-profile',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [HeaderComponent, RouterLink, ReactiveFormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class ProfileComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly topicsApi = inject(TopicService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder);

  readonly profile = signal<UserProfile | null>(null);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly busyId = signal<number | null>(null);
  readonly error = signal<string | null>(null);
  readonly saveError = signal<string | null>(null);
  readonly saveSuccess = signal(false);
  readonly actionError = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.pattern(PASSWORD_PATTERN)]],
  });

  ngOnInit(): void {
    this.loadProfile();
  }

  save(): void {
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
          this.saveError.set(this.readApiMessage(err) ?? 'Enregistrement impossible.');
        },
      });
  }

  unsubscribe(topic: Topic): void {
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
          this.actionError.set(this.readApiMessage(err) ?? 'Désabonnement impossible.');
        },
      });
  }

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
          this.error.set(this.readApiMessage(err) ?? 'Impossible de charger le profil.');
        },
      });
  }

  private readApiMessage(err: HttpErrorResponse): string | undefined {
    return typeof err.error?.message === 'string' ? err.error.message : undefined;
  }
}
