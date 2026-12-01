import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ALICE, authStub, submitForm, typeInto } from '../../testing/auth-stub';
import { AuthService } from '../auth-service';
import { Login } from './login';

describe('Login', () => {
  let auth: ReturnType<typeof authStub>;
  let navigate: jest.SpyInstance;

  async function render() {
    const fixture = TestBed.createComponent(Login);
    await fixture.whenStable();
    return fixture;
  }

  beforeEach(async () => {
    auth = authStub(false);
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    }).compileComponents();
    navigate = jest.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });

  it('does not call the API when the form is empty', async () => {
    const fixture = await render();

    submitForm(fixture.nativeElement);

    expect(auth.login).not.toHaveBeenCalled();
  });

  it('logs in with e-mail or username and opens the feed', async () => {
    auth.login.mockReturnValue(of({ token: 'jwt', type: 'Bearer', user: ALICE }));
    const fixture = await render();

    typeInto(fixture.nativeElement, '#login-id', 'alice');
    typeInto(fixture.nativeElement, '#login-password', 'Password1!');
    submitForm(fixture.nativeElement);

    expect(auth.login).toHaveBeenCalledWith({ login: 'alice', password: 'Password1!' });
    expect(navigate).toHaveBeenCalledWith('/feed');
  });

  it('shows the API error message on bad credentials', async () => {
    auth.login.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 401, error: { message: 'Identifiants invalides.' } })),
    );
    const fixture = await render();

    typeInto(fixture.nativeElement, '#login-id', 'alice');
    typeInto(fixture.nativeElement, '#login-password', 'wrong');
    submitForm(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('Identifiants invalides.');
    expect(navigate).not.toHaveBeenCalled();
  });
});
