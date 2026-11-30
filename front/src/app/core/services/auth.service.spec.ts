import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthResponse } from '../models/auth.model';
import { AuthService } from './auth.service';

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
});
