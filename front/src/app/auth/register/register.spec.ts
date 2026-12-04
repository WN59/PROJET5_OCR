import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ALICE, authStub, submitForm, typeInto } from '../../testing/auth-stub';
import { AuthService } from '../auth-service';
import { Register } from './register';

describe('Register', () => {
  let auth: ReturnType<typeof authStub>;
  let navigate: jest.SpyInstance;

  async function renderFilled(password: string) {
    const fixture = TestBed.createComponent(Register);
    await fixture.whenStable();
    typeInto(fixture.nativeElement, '#register-username', 'newbie');
    typeInto(fixture.nativeElement, '#register-email', 'new@mdd.local');
    typeInto(fixture.nativeElement, '#register-password', password);
    return fixture;
  }

  beforeEach(async () => {
    auth = authStub(false);
    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    }).compileComponents();
    navigate = jest.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });

  it.each(['short1!', 'nouppercase1!', 'NOLOWERCASE1!', 'NoDigitHere!', 'NoSpecial123'])(
    'refuses the weak password "%s" without calling the API',
    async (password) => {
      const fixture = await renderFilled(password);

      submitForm(fixture.nativeElement);
      await fixture.whenStable();

      expect(auth.register).not.toHaveBeenCalled();
      expect(fixture.nativeElement.querySelector('#register-password-hint')).not.toBeNull();
    },
  );

  it.each(['Aa1!' + 'x'.repeat(69), 'Motdepassé1!'])(
    'refuses a password over 72 characters or with an accent without calling the API',
    async (password) => {
      const fixture = await renderFilled(password);

      submitForm(fixture.nativeElement);
      await fixture.whenStable();

      expect(auth.register).not.toHaveBeenCalled();
      expect(fixture.nativeElement.querySelector('#register-password-hint').textContent).toContain('72 caractères');
    },
  );

  it('creates the account and opens the feed', async () => {
    auth.register.mockReturnValue(of({ token: 'jwt', type: 'Bearer', user: ALICE }));
    const fixture = await renderFilled('Password1!');

    submitForm(fixture.nativeElement);

    expect(auth.register).toHaveBeenCalledWith({
      username: 'newbie',
      email: 'new@mdd.local',
      password: 'Password1!',
    });
    expect(navigate).toHaveBeenCalledWith('/feed');
  });

  it('shows the conflict message when the e-mail is taken', async () => {
    auth.register.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 409, error: { message: 'Cet e-mail est déjà utilisé.' } })),
    );
    const fixture = await renderFilled('Password1!');

    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Cet e-mail est déjà utilisé.');
  });
});
