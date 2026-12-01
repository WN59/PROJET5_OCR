import { DatePipe, SlicePipe } from '@angular/common';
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
import { Header } from '../layout/header/header';
import { Post } from '../posts/post';
import { FeedSort, PostService } from '../posts/post-service';
import { apiErrorMessage } from '../shared/api-error';

/**
 * Fil d’actualité : articles des thèmes suivis, du plus récent au plus ancien par défaut.
 */
@Component({
  selector: 'app-feed',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Header, RouterLink, DatePipe, SlicePipe],
  templateUrl: './feed.html',
  styleUrl: './feed.scss',
})
export class Feed implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly posts = signal<Post[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly sort = signal<FeedSort>('desc');

  /** Charge le fil au premier affichage. */
  ngOnInit(): void {
    this.load();
  }

  /** Inverse l’ordre chronologique et recharge le fil. */
  protected toggleSort(): void {
    this.sort.update((s) => (s === 'desc' ? 'asc' : 'desc'));
    this.load();
  }

  /** Demande le fil à l’API dans l’ordre choisi. */
  private load(): void {
    this.loading.set(true);
    this.error.set(null);

    this.postsApi
      .feed(this.sort())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (posts) => {
          this.posts.set(posts);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.error.set(
            apiErrorMessage(err, 'Impossible de charger le fil d’actualité.'),
          );
        },
      });
  }
}
