import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { PostService } from './post.service';

describe('PostService', () => {
  let service: PostService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PostService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('create posts to /posts', () => {
    service.create({ title: 'T', content: 'C', topicId: 1 }).subscribe((post) => {
      expect(post.title).toBe('T');
    });

    const req = http.expectOne(`${environment.apiUrl}/posts`);
    expect(req.request.method).toBe('POST');
    req.flush({
      id: 10,
      title: 'T',
      content: 'C',
      topicId: 1,
      topicName: 'Java',
      authorId: 1,
      authorUsername: 'alice',
      createdAt: '2026-01-01T00:00:00Z',
    });
  });

  it('feed requests subscribed posts with sort', () => {
    service.feed('asc').subscribe((posts) => {
      expect(posts.length).toBe(1);
    });

    const req = http.expectOne(`${environment.apiUrl}/posts/feed?sort=asc`);
    expect(req.request.method).toBe('GET');
    req.flush([
      {
        id: 1,
        title: 'T',
        content: 'C',
        topicId: 1,
        topicName: 'Java',
        authorId: 1,
        authorUsername: 'alice',
        createdAt: '2026-01-01T00:00:00Z',
      },
    ]);
  });
});

