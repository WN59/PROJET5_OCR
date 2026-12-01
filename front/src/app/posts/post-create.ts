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
import { Router, RouterLink } from '@angular/router';
import { Header } from '../layout/header/header';
import { TopicService } from '../topics/topic-service';
import { Topic } from '../topics/topic';
import { PostService } from './post-service';
import { apiErrorMessage } from '../shared/api-error';

/**
 * Création d’un article : choix du thème, titre et contenu. Ouvre l’article une fois publié.
 */
@Component({
  selector: 'app-post-create',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, Header, RouterLink],
  templateUrl: './post-create.html',
  styleUrl: './post-create.scss',
})
export class PostCreate implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly topicsApi = inject(TopicService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly topics = signal<Topic[]>([]);
  protected readonly loadingTopics = signal(true);
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    topicId: ['', Validators.required],
    content: ['', Validators.required],
  });

  /** Charge les thèmes et présélectionne le premier. */
  ngOnInit(): void {
    this.topicsApi
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (topics) => {
          this.topics.set(topics);
          this.loadingTopics.set(false);
          if (topics.length) {
            this.form.patchValue({ topicId: String(topics[0].id) });
          }
        },
        error: (err: HttpErrorResponse) => {
          this.loadingTopics.set(false);
          this.error.set(
            apiErrorMessage(err, 'Impossible de charger les thèmes.'),
          );
        },
      });
  }

  /** Valide le formulaire, publie l’article puis ouvre son détail. */
  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);

    const raw = this.form.getRawValue();
    this.postsApi
      .create({
        title: raw.title,
        content: raw.content,
        topicId: Number(raw.topicId),
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (post) => {
          this.submitting.set(false);
          void this.router.navigate(['/posts', post.id]);
        },
        error: (err: HttpErrorResponse) => {
          this.submitting.set(false);
          this.error.set(
            apiErrorMessage(err, 'Publication impossible.'),
          );
        },
      });
  }
}
