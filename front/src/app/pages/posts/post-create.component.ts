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
import { Router } from '@angular/router';
import { HeaderComponent } from '../../core/layout/header/header.component';
import { Topic } from '../../core/models/topic.model';
import { PostService } from '../../core/services/post.service';
import { TopicService } from '../../core/services/topic.service';

@Component({
  selector: 'app-post-create',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, HeaderComponent],
  templateUrl: './post-create.component.html',
  styleUrl: './post-create.component.scss',
})
export class PostCreateComponent implements OnInit {
  private readonly postsApi = inject(PostService);
  private readonly topicsApi = inject(TopicService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly topics = signal<Topic[]>([]);
  readonly loadingTopics = signal(true);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    topicId: ['', Validators.required],
    content: ['', Validators.required],
  });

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
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Impossible de charger les thèmes.',
          );
        },
      });
  }

  submit(): void {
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
            typeof err.error?.message === 'string'
              ? err.error.message
              : 'Publication impossible.',
          );
        },
      });
  }
}
