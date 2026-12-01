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
import { AuthService } from '../auth/auth-service';
import { Post } from './post';
import { PostService } from './post-service';
import { apiErrorMessage } from '../shared/api-error';

/**
 * Liste de tous les articles, tous thèmes confondus (découverte de thèmes non suivis).
 */
@Component({
  selector: 'app-posts-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Header, RouterLink, DatePipe, SlicePipe],
  templateUrl: './posts-list.html',
  styleUrl: './posts-list.scss',
})
export class PostsList implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly auth = inject(AuthService);

  protected readonly posts = signal<Post[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  /** Charge les articles au premier affichage. */
  ngOnInit(): void {
    this.postsApi
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (posts) => {
          this.posts.set(posts);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.error.set(
            apiErrorMessage(err, 'Impossible de charger les articles.'),
          );
        },
      });
  }
}
