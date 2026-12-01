import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { Post } from '../posts/post';
import { PostService } from '../posts/post-service';
import { authStub } from '../testing/auth-stub';
import { Feed } from './feed';

const POSTS: Post[] = [
  {
    id: 2,
    title: 'Récent',
    content: 'B',
    topicId: 1,
    topicName: 'Java',
    authorId: 1,
    authorUsername: 'alice',
    createdAt: '2026-11-29T10:00:00Z',
  },
  {
    id: 1,
    title: 'Ancien',
    content: 'A',
    topicId: 1,
    topicName: 'Java',
    authorId: 2,
    authorUsername: 'bob',
    createdAt: '2026-11-20T10:00:00Z',
  },
];

describe('Feed', () => {
  let postService: { feed: jest.Mock };

  async function render() {
    await TestBed.configureTestingModule({
      imports: [Feed],
      providers: [
        provideRouter([]),
        { provide: PostService, useValue: postService },
        { provide: AuthService, useValue: authStub() },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(Feed);
    await fixture.whenStable();
    return fixture;
  }

  const titles = (root: HTMLElement) =>
    Array.from(root.querySelectorAll('.mdd-card__title')).map((el) => el.textContent?.trim());

  it('shows the feed most recent first by default', async () => {
    postService = { feed: jest.fn(() => of(POSTS)) };
    const fixture = await render();

    expect(postService.feed).toHaveBeenCalledWith('desc');
    expect(titles(fixture.nativeElement)).toEqual(['Récent', 'Ancien']);
  });

  it('reloads oldest first when the sort button is clicked', async () => {
    postService = { feed: jest.fn((sort: string) => of(sort === 'asc' ? [...POSTS].reverse() : POSTS)) };
    const fixture = await render();

    fixture.nativeElement.querySelector('.app-toolbar__sort').click();
    await fixture.whenStable();

    expect(postService.feed).toHaveBeenLastCalledWith('asc');
    expect(titles(fixture.nativeElement)).toEqual(['Ancien', 'Récent']);
  });

  it('invites the user to follow topics when the feed is empty', async () => {
    postService = { feed: jest.fn(() => of([])) };
    const fixture = await render();

    expect(fixture.nativeElement.querySelector('a[href="/topics"]')).not.toBeNull();
  });

  it('shows an error when the API fails', async () => {
    postService = { feed: jest.fn(() => throwError(() => new HttpErrorResponse({ status: 0 }))) };
    const fixture = await render();

    expect(fixture.nativeElement.textContent).toContain("Impossible de charger le fil d'actualité.");
  });
});
