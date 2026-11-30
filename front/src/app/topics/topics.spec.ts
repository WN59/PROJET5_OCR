import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { Topics } from './topics';
import { TopicService } from './topic-service';

describe('Topics', () => {
  const topics = [
    { id: 1, name: 'Java', description: 'JVM' },
    { id: 2, name: 'Angular', description: 'SPA' },
  ];
  let topicService: { list: ReturnType<typeof vi.fn>; subscribe: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    topicService = {
      list: vi.fn(() => of(topics)),
      subscribe: vi.fn(() => of(topics[1])),
    };
    const auth = {
      isLoggedIn: signal(true),
      user: signal(null),
      me: vi.fn(() => of({ id: 1, email: 'a@mdd.local', username: 'alice', subscriptions: [topics[0]] })),
      logout: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [Topics],
      providers: [
        provideRouter([]),
        { provide: TopicService, useValue: topicService },
        { provide: AuthService, useValue: auth },
      ],
    }).compileComponents();
  });

  function buttons(fixture: ReturnType<typeof TestBed.createComponent<Topics>>): HTMLButtonElement[] {
    return Array.from(fixture.nativeElement.querySelectorAll('button.app-card-action'));
  }

  it('shows an inactive "Déjà abonné" button for subscribed topics', async () => {
    const fixture = TestBed.createComponent(Topics);
    await fixture.whenStable();

    const [java, angular] = buttons(fixture);
    expect(java.textContent?.trim()).toBe('Déjà abonné');
    expect(java.disabled).toBe(true);
    expect(java.classList).toContain('app-card-action--done');
    expect(angular.textContent?.trim()).toBe('S’abonner');
    expect(angular.classList).not.toContain('app-card-action--done');
    expect(angular.disabled).toBe(false);
  });

  it('subscribes and then disables the button', async () => {
    const fixture = TestBed.createComponent(Topics);
    await fixture.whenStable();

    buttons(fixture)[1].click();
    await fixture.whenStable();

    expect(topicService.subscribe).toHaveBeenCalledWith(2);
    const angular = buttons(fixture)[1];
    expect(angular.textContent?.trim()).toBe('Déjà abonné');
    expect(angular.disabled).toBe(true);
  });
});
