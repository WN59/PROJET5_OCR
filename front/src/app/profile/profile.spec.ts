import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../auth/auth-service';
import { ALICE, authStub, submitForm, typeInto } from '../testing/auth-stub';
import { TopicService } from '../topics/topic-service';
import { Profile } from './profile';

describe('Profile', () => {
  let auth: ReturnType<typeof authStub>;
  let topicService: { unsubscribe: jest.Mock };

  async function render() {
    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: auth },
        { provide: TopicService, useValue: topicService },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(Profile);
    await fixture.whenStable();
    return fixture;
  }

  beforeEach(() => {
    auth = authStub();
    topicService = { unsubscribe: jest.fn(() => of(undefined)) };
  });

  it('fills the form with the current profile and lists subscriptions', async () => {
    const fixture = await render();
    const root: HTMLElement = fixture.nativeElement;

    expect(root.querySelector<HTMLInputElement>('#profile-username')!.value).toBe('alice');
    expect(root.querySelector<HTMLInputElement>('#profile-email')!.value).toBe('alice@mdd.local');
    expect(root.querySelector<HTMLInputElement>('#profile-password')!.value).toBe('');
    expect(root.textContent).toContain('Java');
  });

  it('saves the profile and keeps the password when the field is empty', async () => {
    auth.updateProfile.mockReturnValue(
      of({ token: 'new', type: 'Bearer', user: { ...ALICE, username: 'alice2' } }),
    );
    const fixture = await render();

    typeInto(fixture.nativeElement, '#profile-username', ' alice2 ');
    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(auth.updateProfile).toHaveBeenCalledWith({ username: 'alice2', email: 'alice@mdd.local', password: '' });
    expect(fixture.nativeElement.textContent).toContain('Profil enregistré.');
  });

  it('sends the new password when it is filled', async () => {
    auth.updateProfile.mockReturnValue(of({ token: 'new', type: 'Bearer', user: ALICE }));
    const fixture = await render();

    typeInto(fixture.nativeElement, '#profile-password', 'NewPass1!');
    submitForm(fixture.nativeElement);

    expect(auth.updateProfile).toHaveBeenCalledWith(expect.objectContaining({ password: 'NewPass1!' }));
  });

  it('refuses a weak new password', async () => {
    const fixture = await render();

    typeInto(fixture.nativeElement, '#profile-password', 'weak');
    submitForm(fixture.nativeElement);

    expect(auth.updateProfile).not.toHaveBeenCalled();
  });

  it('refuses a new password over 72 characters', async () => {
    const fixture = await render();

    typeInto(fixture.nativeElement, '#profile-password', 'Aa1!' + 'x'.repeat(69));
    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(auth.updateProfile).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('72 caractères');
  });

  it('shows the API error when saving fails', async () => {
    auth.updateProfile.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 409, error: { message: "Ce nom d'utilisateur est déjà utilisé." } })),
    );
    const fixture = await render();

    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain("Ce nom d'utilisateur est déjà utilisé.");
  });

  it('unsubscribes from a topic and removes it from the list', async () => {
    const fixture = await render();
    const button = Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Se désabonner'),
    )!;

    button.click();
    await fixture.whenStable();

    expect(topicService.unsubscribe).toHaveBeenCalledWith(1);
    expect(fixture.nativeElement.textContent).not.toContain('Se désabonner');
  });

  it('shows an error when the profile cannot be loaded', async () => {
    auth.me.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    const fixture = await render();

    expect(fixture.nativeElement.textContent).toContain('Impossible de charger le profil.');
  });
});
