import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { authStub, submitForm, typeInto } from '../testing/auth-stub';
import { TopicService } from '../topics/topic-service';
import { PostCreate } from './post-create';
import { PostService } from './post-service';

describe('PostCreate', () => {
  let postService: { create: jest.Mock };
  let topicService: { list: jest.Mock };
  let navigate: jest.SpyInstance;

  async function render() {
    await TestBed.configureTestingModule({
      imports: [PostCreate],
      providers: [
        provideRouter([]),
        { provide: PostService, useValue: postService },
        { provide: TopicService, useValue: topicService },
        { provide: AuthService, useValue: authStub() },
      ],
    }).compileComponents();
    navigate = jest.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(PostCreate);
    await fixture.whenStable();
    return fixture;
  }

  beforeEach(() => {
    postService = { create: jest.fn() };
    topicService = {
      list: jest.fn(() =>
        of([
          { id: 1, name: 'Java', description: '' },
          { id: 2, name: 'Angular', description: '' },
        ]),
      ),
    };
  });

  it('preselects the first topic', async () => {
    const fixture = await render();

    const select: HTMLSelectElement = fixture.nativeElement.querySelector('#post-topic');
    expect(select.options).toHaveLength(2);
    expect(select.value).toBe('1');
  });

  it('does not publish without title and content', async () => {
    const fixture = await render();

    submitForm(fixture.nativeElement);

    expect(postService.create).not.toHaveBeenCalled();
  });

  it('publishes the post then opens it', async () => {
    postService.create.mockReturnValue(of({ id: 12 }));
    const fixture = await render();

    typeInto(fixture.nativeElement, '#post-topic', '2');
    typeInto(fixture.nativeElement, '#post-title', 'Mon article');
    typeInto(fixture.nativeElement, '#post-content', 'Mon contenu');
    submitForm(fixture.nativeElement);

    expect(postService.create).toHaveBeenCalledWith({ title: 'Mon article', content: 'Mon contenu', topicId: 2 });
    expect(navigate).toHaveBeenCalledWith(['/posts', 12]);
  });

  it('shows the API error when publishing fails', async () => {
    postService.create.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 404, error: { message: 'Topic introuvable (id=2).' } })),
    );
    const fixture = await render();

    typeInto(fixture.nativeElement, '#post-title', 'T');
    typeInto(fixture.nativeElement, '#post-content', 'C');
    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Topic introuvable (id=2).');
  });

  it('shows an error when topics cannot be loaded', async () => {
    topicService.list.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    const fixture = await render();

    expect(fixture.nativeElement.textContent).toContain('Impossible de charger les thèmes.');
  });
});
