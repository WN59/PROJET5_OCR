import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { authStub } from '../testing/auth-stub';
import { PostService } from './post-service';
import { PostsList } from './posts-list';

describe('PostsList', () => {
  async function render(list: jest.Mock) {
    await TestBed.configureTestingModule({
      imports: [PostsList],
      providers: [
        provideRouter([]),
        { provide: PostService, useValue: { list } },
        { provide: AuthService, useValue: authStub() },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(PostsList);
    await fixture.whenStable();
    return fixture;
  }

  it('lists every post with a link to its detail', async () => {
    const fixture = await render(
      jest.fn(() =>
        of([
          {
            id: 4,
            title: 'Un article',
            content: 'Texte',
            topicId: 1,
            topicName: 'Java',
            authorId: 1,
            authorUsername: 'alice',
            createdAt: '2026-11-29T10:00:00Z',
          },
        ]),
      ),
    );

    const link: HTMLAnchorElement = fixture.nativeElement.querySelector('a[href="/posts/4"]');
    expect(link.textContent).toContain('Un article');
  });

  it('shows an error when the API fails', async () => {
    const fixture = await render(jest.fn(() => throwError(() => new HttpErrorResponse({ status: 500 }))));

    expect(fixture.nativeElement.textContent).toContain('Impossible de charger les articles.');
  });
});
