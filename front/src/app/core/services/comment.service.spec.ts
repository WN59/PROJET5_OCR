import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { CommentService } from './comment.service';

describe('CommentService', () => {
  let service: CommentService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CommentService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('create posts comment under post id', () => {
    service.create(5, { content: 'Nice' }).subscribe((comment) => {
      expect(comment.content).toBe('Nice');
    });

    const req = http.expectOne(`${environment.apiUrl}/posts/5/comments`);
    expect(req.request.method).toBe('POST');
    req.flush({
      id: 1,
      content: 'Nice',
      postId: 5,
      authorId: 1,
      authorUsername: 'alice',
      createdAt: '2026-01-01T00:00:00Z',
    });
  });
});
