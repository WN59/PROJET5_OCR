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
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth-service';
import { Header } from '../layout/header/header';
import { Topic } from './topic';
import { TopicService } from './topic-service';
import { apiErrorMessage } from '../shared/api-error';

/**
 * Liste de tous les thèmes avec le bouton d'abonnement ; une fois abonné, le bouton
 * devient inactif et affiche « Déjà abonné ».
 */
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

  /** Charge les thèmes et, si l'utilisateur est connecté, ses abonnements. */
  ngOnInit(): void {
    this.loadTopics();
    if (this.auth.isLoggedIn()) {
      this.refreshSubscriptions();
    }
  }

  /**
   * @param topicId identifiant du thème
   * @returns `true` si l'utilisateur suit déjà ce thème
   */
  protected isSubscribed(topicId: number): boolean {
    return this.subscribedIds().has(topicId);
  }

  /**
   * Spec ORION : s'abonner depuis la page Thèmes ; une fois abonné, le bouton devient
   * inactif (« Déjà abonné »). Le désabonnement se fait uniquement depuis le profil.
   */
  protected subscribe(topic: Topic): void {
    if (!this.auth.isLoggedIn()) {
      void this.router.navigateByUrl('/login');
      return;
    }
    if (this.busyId() !== null || this.isSubscribed(topic.id)) {
      return;
    }

    this.actionError.set(null);
    this.busyId.set(topic.id);

    this.topicsApi
      .subscribe(topic.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.subscribedIds.update((ids) => new Set(ids).add(topic.id));
          this.busyId.set(null);
        },
        error: (err: HttpErrorResponse) => {
          this.busyId.set(null);
          this.actionError.set(apiErrorMessage(err, 'Abonnement impossible.'));
        },
      });
  }

  /** Charge la liste des thèmes. */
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
            apiErrorMessage(err, 'Impossible de charger les thèmes. Vérifie que Docker et le back tournent.'),
          );
        },
      });
  }

  /** Relit les abonnements depuis le profil pour afficher l'état des boutons. */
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
}
