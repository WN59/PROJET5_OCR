import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { Header } from '../layout/header/header';
import { Topic } from './topic';
import { TopicService } from './topic-service';

@Component({
  selector: 'app-topics',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Header],
  templateUrl: './topics.html',
  styleUrl: './topics.scss',
})
export class Topics implements OnInit {
  private readonly topicsApi = inject(TopicService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly topics = signal<Topic[]>([]);
  private readonly subscribedIds = signal<Set<number>>(new Set());
  protected readonly loading = signal(true);
  protected readonly busyId = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);

  protected readonly isLoggedIn = computed(() => this.auth.isLoggedIn());

  ngOnInit(): void {
    this.loadTopics();
    if (this.auth.isLoggedIn()) {
      this.refreshSubscriptions();
    }
  }

  protected isSubscribed(topicId: number): boolean {
    return this.subscribedIds().has(topicId);
  }

  protected toggle(topic: Topic): void {
    if (!this.auth.isLoggedIn()) {
      void this.router.navigateByUrl('/login');
      return;
    }
    if (this.busyId() !== null) {
      return;
    }

    this.actionError.set(null);
    this.busyId.set(topic.id);

    const subscribed = this.isSubscribed(topic.id);
    const request$: Observable<unknown> = subscribed
      ? this.topicsApi.unsubscribe(topic.id)
      : this.topicsApi.subscribe(topic.id);

    request$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.subscribedIds.update((ids) => {
          const next = new Set(ids);
          if (subscribed) {
            next.delete(topic.id);
          } else {
            next.add(topic.id);
          }
          return next;
        });
        this.busyId.set(null);
        this.refreshSubscriptions();
      },
      error: (err: HttpErrorResponse) => {
        this.busyId.set(null);
        this.actionError.set(this.readApiMessage(err) ?? 'Action impossible.');
      },
    });
  }

  private loadTopics(): void {
    this.loading.set(true);
    this.error.set(null);

    this.topicsApi
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (topics) => {
          this.topics.set(topics);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.error.set(
            this.readApiMessage(err) ??
              'Impossible de charger les thèmes. Vérifie que Docker et le back tournent.',
          );
        },
      });
  }

  private refreshSubscriptions(): void {
    this.auth
      .me()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.subscribedIds.set(new Set(profile.subscriptions.map((t) => t.id)));
        },
        error: () => {
          /* session invalide gérée ailleurs */
        },
      });
  }

  private readApiMessage(err: HttpErrorResponse): string | undefined {
    return typeof err.error?.message === 'string' ? err.error.message : undefined;
  }
}
