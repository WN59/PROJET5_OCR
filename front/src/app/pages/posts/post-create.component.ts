import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { Topic } from '../../core/models/topic.model';
import { PostService } from '../../core/services/post.service';
import { TopicService } from '../../core/services/topic.service';

@Component({
  selector: 'app-post-create',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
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
    topicId: [0 as number, [Validators.required, Validators.min(1)]],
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
            this.form.patchValue({ topicId: topics[0].id });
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

    this.postsApi
      .create(this.form.getRawValue())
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
