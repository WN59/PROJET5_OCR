import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Post } from '../../core/models/post.model';
import { FeedSort, PostService } from '../../core/services/post.service';

@Component({
  selector: 'app-feed',
  imports: [MatButtonModule, RouterLink, DatePipe],
  templateUrl: './feed.component.html',
  styleUrl: './feed.component.scss',
})
export class FeedComponent implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly destroyRef = inject(DestroyRef);

  readonly posts = signal<Post[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly sort = signal<FeedSort>('desc');

  ngOnInit(): void {
    this.load();
  }

  setSort(sort: FeedSort): void {
    if (this.sort() === sort) {
      return;
    }
    this.sort.set(sort);
    this.load();
  }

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
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Impossible de charger le fil d’actualité.',
          );
        },
      });
  }
}
