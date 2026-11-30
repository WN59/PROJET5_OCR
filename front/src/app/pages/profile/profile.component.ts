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
import { RouterLink } from '@angular/router';
import { HeaderComponent } from '../../core/layout/header/header.component';
import { UserProfile } from '../../core/models/auth.model';
import { Topic } from '../../core/models/topic.model';
import { AuthService } from '../../core/services/auth.service';
import { TopicService } from '../../core/services/topic.service';

@Component({
  selector: 'app-profile',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [HeaderComponent, RouterLink],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class ProfileComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly topicsApi = inject(TopicService);
  private readonly destroyRef = inject(DestroyRef);

  readonly profile = signal<UserProfile | null>(null);
  readonly loading = signal(true);
  readonly busyId = signal<number | null>(null);
  readonly error = signal<string | null>(null);
  readonly actionError = signal<string | null>(null);

  ngOnInit(): void {
    this.loadProfile();
  }

  logout(): void {
    this.auth.logout();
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
