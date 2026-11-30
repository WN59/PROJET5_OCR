import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Comment } from '../../core/models/comment.model';
import { Post } from '../../core/models/post.model';
import { CommentService } from '../../core/services/comment.service';
import { PostService } from '../../core/services/post.service';

@Component({
  selector: 'app-post-detail',
  imports: [
    MatButtonModule,
    RouterLink,
    DatePipe,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './post-detail.component.html',
  styleUrl: './post-detail.component.scss',
})
export class PostDetailComponent implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly commentsApi = inject(CommentService);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder);

  readonly post = signal<Post | null>(null);
  readonly comments = signal<Comment[]>([]);
  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);
  readonly commentError = signal<string | null>(null);

  private postId = 0;

  readonly form = this.fb.nonNullable.group({
    content: ['', Validators.required],
  });

  ngOnInit(): void {
    this.postId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(this.postId) || this.postId <= 0) {
      this.loading.set(false);
      this.error.set('Article introuvable.');
      return;
    }

    this.postsApi
      .getById(this.postId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (post) => {
          this.post.set(post);
          this.loading.set(false);
          this.loadComments();
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.error.set(
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Impossible de charger l’article.',
          );
        },
      });
  }

  submitComment(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.commentError.set(null);

    this.commentsApi
      .create(this.postId, this.form.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (comment) => {
          this.comments.update((list) => [...list, comment]);
          this.form.reset({ content: '' });
          this.submitting.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.submitting.set(false);
          this.commentError.set(
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Publication du commentaire impossible.',
          );
        },
      });
  }

  private loadComments(): void {
    this.commentsApi
      .listByPost(this.postId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (comments) => this.comments.set(comments),
        error: (err: HttpErrorResponse) => {
          this.commentError.set(
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Impossible de charger les commentaires.',
          );
        },
      });
  }
}
