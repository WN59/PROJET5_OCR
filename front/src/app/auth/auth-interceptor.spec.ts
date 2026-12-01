import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { authStub } from '../testing/auth-stub';
import { authInterceptor } from './auth-interceptor';
import { AuthService } from './auth-service';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let navigate: jest.SpyInstance;

  function setUp(loggedIn: boolean) {
    const auth = authStub(loggedIn);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    navigate = jest.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    return auth;
  }

  afterEach(() => backend.verify());

  it('adds the bearer token when the user is logged in', () => {
    setUp(true);

    http.get('/api/posts').subscribe();

    expect(backend.expectOne('/api/posts').request.headers.get('Authorization')).toBe('Bearer jwt');
  });

  it('sends no Authorization header without token', () => {
    setUp(false);

    http.get('/api/topics').subscribe();

    expect(backend.expectOne('/api/topics').request.headers.has('Authorization')).toBe(false);
  });

  it('clears the session and redirects to /login on 401 (expired token)', () => {
    const auth = setUp(true);

    http.get('/api/posts/feed').subscribe({ error: () => undefined });
    backend.expectOne('/api/posts/feed').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.clearSession).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith('/login');
  });

  it('leaves a failed login to the login screen', () => {
    const auth = setUp(true);

    http.post('/api/auth/login', {}).subscribe({ error: () => undefined });
    backend.expectOne('/api/auth/login').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.clearSession).not.toHaveBeenCalled();
    expect(navigate).not.toHaveBeenCalled();
  });
});
