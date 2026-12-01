import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthResponse } from './auth';
import { AuthService } from './auth-service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('login stores jwt and user', () => {
    const response: AuthResponse = {
      token: 'test-jwt',
      type: 'Bearer',
      user: {
        id: 1,
        email: 'alice@mdd.local',
        username: 'alice',
        subscriptions: [],
      },
    };

    service.login({ login: 'alice', password: 'Password1!' }).subscribe();

    const req = http.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush(response);

    expect(service.token()).toBe('test-jwt');
    expect(service.isLoggedIn()).toBe(true);
    expect(service.user()?.username).toBe('alice');
    expect(localStorage.getItem('mdd_jwt')).toBe('test-jwt');
  });

  it('logout clears session', () => {
    localStorage.setItem('mdd_jwt', 'test-jwt');
    service.logout();
    expect(service.token()).toBeNull();
    expect(service.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('mdd_jwt')).toBeNull();
  });

  it('clearSession clears token without requiring navigation side-effects', () => {
    localStorage.setItem('mdd_jwt', 'test-jwt');
    service.clearSession();
    expect(service.token()).toBeNull();
    expect(service.isLoggedIn()).toBe(false);
  });
  it('register stores the session of the new account', () => {
    service.register({ email: 'new@mdd.local', username: 'newbie', password: 'Password1!' }).subscribe();

    const req = http.expectOne('/api/auth/register');
    expect(req.request.method).toBe('POST');
    req.flush({ token: 'new-jwt', type: 'Bearer', user: { id: 5, email: 'new@mdd.local', username: 'newbie', subscriptions: [] } });

    expect(localStorage.getItem('mdd_jwt')).toBe('new-jwt');
    expect(service.user()?.username).toBe('newbie');
  });

  it('updateProfile sends PUT /me and keeps the refreshed token', () => {
    service.updateProfile({ email: 'a2@mdd.local', username: 'alice2', password: '' }).subscribe();

    const req = http.expectOne('/api/auth/me');
    expect(req.request.method).toBe('PUT');
    req.flush({ token: 'refreshed', type: 'Bearer', user: { id: 1, email: 'a2@mdd.local', username: 'alice2', subscriptions: [] } });

    expect(service.token()).toBe('refreshed');
    expect(service.user()?.username).toBe('alice2');
  });
});

describe('AuthService — persistance de la connexion', () => {
  function create(storedToken: string | null) {
    localStorage.clear();
    if (storedToken) {
      localStorage.setItem('mdd_jwt', storedToken);
    }
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    return { service: TestBed.inject(AuthService), http: TestBed.inject(HttpTestingController) };
  }

  afterEach(() => localStorage.clear());

  it('restores the user from the stored token after a reload', () => {
    const { service, http } = create('stored-jwt');
    expect(service.isLoggedIn()).toBe(true);

    service.restoreSession();
    http.expectOne('/api/auth/me').flush({ id: 1, email: 'alice@mdd.local', username: 'alice', subscriptions: [] });

    expect(service.user()?.username).toBe('alice');
    http.verify();
  });

  it('logs out when the stored token is no longer accepted', () => {
    const { service, http } = create('expired-jwt');

    service.restoreSession();
    http.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(service.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('mdd_jwt')).toBeNull();
    http.verify();
  });

  it('does nothing without a stored token', () => {
    const { service, http } = create(null);

    service.restoreSession();

    http.expectNone('/api/auth/me');
    expect(service.isLoggedIn()).toBe(false);
  });
});
