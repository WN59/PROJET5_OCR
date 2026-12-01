import { DatePipe } from '@angular/common';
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
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Header } from '../layout/header/header';
import { Comment } from './comment';
import { Post } from './post';
import { CommentService } from './comment-service';
import { PostService } from './post-service';
import { apiErrorMessage } from '../shared/api-error';

/**
 * Détail d'un article (thème, titre, auteur, date, contenu) avec ses commentaires
 * et le formulaire d'ajout de commentaire.
 */
@Component({
  selector: 'app-post-detail',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [Header, DatePipe, ReactiveFormsModule, RouterLink],
  templateUrl: './post-detail.html',
  styleUrl: './post-detail.scss',
})
export class PostDetail implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly commentsApi = inject(CommentService);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder);

  protected readonly post = signal<Post | null>(null);
  protected readonly comments = signal<Comment[]>([]);
  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly commentError = signal<string | null>(null);

  private postId = 0;

  protected readonly form = this.fb.nonNullable.group({
    content: ['', Validators.required],
  });

  /** Lit l'identifiant dans l'URL, charge l'article puis ses commentaires. */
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
            apiErrorMessage(err, "Impossible de charger l'article."),
          );
        },
      });
  }

  /** Publie le commentaire, l'ajoute à la liste et vide le champ. */
  protected submitComment(): void {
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
            apiErrorMessage(err, 'Publication du commentaire impossible.'),
          );
        },
      });
  }

  /** Charge les commentaires de l'article affiché. */
  private loadComments(): void {
    this.commentsApi
      .listByPost(this.postId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (comments) => this.comments.set(comments),
        error: (err: HttpErrorResponse) => {
          this.commentError.set(
            apiErrorMessage(err, 'Impossible de charger les commentaires.'),
          );
        },
      });
  }
}
