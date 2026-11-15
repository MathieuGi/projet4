import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { TEST_SESSION_INFORMATION } from 'src/app/test-data/test-session-information';
import { LoginRequest } from '../models/loginRequest.interface';
import { RegisterRequest } from '../models/registerRequest.interface';
import { SessionInformation } from '../models/sessionInformation.interface';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const loginRequest: LoginRequest = {
    email: 'test@test.fr',
    password: 'password',
  };

  const registerRequest: RegisterRequest = {
    email: 'test@test.fr',
    firstName: 'Firstname',
    lastName: 'Lastname',
    password: 'password',
  };

  const sessionInformation: SessionInformation = TEST_SESSION_INFORMATION;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('register should POST the request body to /api/auth/register', () => {
    let completed = false;
    service.register(registerRequest).subscribe({
      complete: () => (completed = true),
    });

    const req = httpMock.expectOne('/api/auth/register');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(registerRequest);

    req.flush(null);

    expect(completed).toBe(true);
  });

  it('login should POST the credentials to /api/auth/login and return the session information', () => {
    let result: SessionInformation | undefined;
    service.login(loginRequest).subscribe((res) => (result = res));

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(loginRequest);

    req.flush(sessionInformation);

    expect(result).toEqual(sessionInformation);
  });
});
