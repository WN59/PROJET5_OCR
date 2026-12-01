import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { authStub, submitForm, typeInto } from '../testing/auth-stub';
import { CommentService } from './comment-service';
import { PostDetail } from './post-detail';
import { PostService } from './post-service';

const POST = {
  id: 7,
  title: 'Démarrer avec Spring Boot',
  content: 'Contenu de l’article',
  topicId: 1,
  topicName: 'Java',
  authorId: 1,
  authorUsername: 'alice',
  createdAt: '2026-11-20T10:00:00Z',
};

describe('PostDetail', () => {
  let postService: { getById: jest.Mock };
  let commentService: { listByPost: jest.Mock; create: jest.Mock };

  async function render(id = '7') {
    await TestBed.configureTestingModule({
      imports: [PostDetail],
      providers: [
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id }) } } },
        { provide: PostService, useValue: postService },
        { provide: CommentService, useValue: commentService },
        { provide: AuthService, useValue: authStub() },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(PostDetail);
    await fixture.whenStable();
    return fixture;
  }

  beforeEach(() => {
    postService = { getById: jest.fn(() => of(POST)) };
    commentService = {
      listByPost: jest.fn(() =>
        of([{ id: 1, content: 'Très utile', postId: 7, authorId: 2, authorUsername: 'bob', createdAt: '' }]),
      ),
      create: jest.fn(),
    };
  });

  it('shows the post with topic, author, date, content and comments', async () => {
    const fixture = await render();
    const text: string = fixture.nativeElement.textContent;

    expect(text).toContain('Démarrer avec Spring Boot');
    expect(text).toContain('alice');
    expect(text).toContain('Java');
    expect(text).toContain('20/11/2026');
    expect(text).toContain('Très utile');
    expect(fixture.nativeElement.querySelector('a.app-back[href="/feed"]')).not.toBeNull();
  });

  it('appends the new comment and clears the field', async () => {
    commentService.create.mockReturnValue(
      of({ id: 2, content: 'Merci !', postId: 7, authorId: 1, authorUsername: 'alice', createdAt: '' }),
    );
    const fixture = await render();

    typeInto(fixture.nativeElement, '#comment-content', 'Merci !');
    submitForm(fixture.nativeElement, '.detail__form');
    await fixture.whenStable();

    expect(commentService.create).toHaveBeenCalledWith(7, { content: 'Merci !' });
    expect(fixture.nativeElement.querySelectorAll('.detail__comment')).toHaveLength(2);
    expect(fixture.nativeElement.querySelector('#comment-content').value).toBe('');
  });

  it('does not send an empty comment', async () => {
    const fixture = await render();

    submitForm(fixture.nativeElement, '.detail__form');

    expect(commentService.create).not.toHaveBeenCalled();
  });

  it('rejects an invalid id without calling the API', async () => {
    const fixture = await render('abc');

    expect(postService.getById).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Article introuvable.');
  });

  it('shows the API message when the post does not exist', async () => {
    postService.getById.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 404, error: { message: 'Post introuvable (id=7).' } })),
    );
    const fixture = await render();

    expect(fixture.nativeElement.textContent).toContain('Post introuvable (id=7).');
  });
});
