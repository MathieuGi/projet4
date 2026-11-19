import { ComponentFixture, TestBed } from '@angular/core/testing';
import { expect, it, jest } from '@jest/globals';

import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { RegisterRequest } from '../../core/models/registerRequest.interface';
import { AuthService } from '../../core/service/auth.service';
import { RegisterComponent } from './register.component';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  const authService = { register: jest.fn() };
  const router = { navigate: jest.fn() };

  const valid: RegisterRequest = {
    email: 'test@test.fr',
    firstName: 'John',
    lastName: 'Doe',
    password: 'secret',
  };

  beforeEach(async () => {
    jest.resetAllMocks();

    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Validation', () => {
    beforeEach(() => {
      component.form.setValue(valid);
    });

    it('should accept valid form', () => {
      expect(component.form.valid).toBe(true);
    });

    it.each(['email', 'firstName', 'lastName', 'password'] as const)(
      'should has error if %s is empty',
      (field) => {
        component.form.controls[field].setValue('');
        expect(component.form.controls[field].hasError('required')).toBe(true);
      },
    );

    it.each(['test', '@test.fr', 'test@', 'space t@t.fr'] as const)(
      'should has email error for %s',
      (email) => {
        component.form.controls.email.setValue(email);
        expect(component.form.controls.email.hasError('email')).toBe(true);
      },
    );

    it.each(['firstName', 'lastName'] as const)(
      'should accept %s between 3 and 20',
      (field) => {
        const c = component.form.controls[field];
        c.setValue('a'.repeat(3));
        expect(c.valid).toBe(true);

        c.setValue('a'.repeat(20));
        expect(c.valid).toBe(true);

        c.setValue('a'.repeat(2));
        expect(c.valid).toBe(false);

        c.setValue('a'.repeat(21));
        expect(c.valid).toBe(false);
      },
    );

    it('should accept password between 3 and 40 characters', () => {
      const passwordField = component.form.controls.password;

      passwordField.setValue('a'.repeat(3));
      expect(passwordField.valid).toBe(true);

      passwordField.setValue('a'.repeat(40));
      expect(passwordField.valid).toBe(true);

      passwordField.setValue('a'.repeat(2));
      expect(passwordField.valid).toBe(false);

      passwordField.setValue('a'.repeat(41));
      expect(passwordField.valid).toBe(false);
    });
  });

  describe('submit', () => {
    beforeEach(() => component.form.setValue(valid));

    it('should call authService.register with form values', () => {
      authService.register.mockReturnValue(of(undefined));
      component.submit();
      expect(authService.register).toHaveBeenCalledWith(valid);
    });

    it('should navigate to /login if success', () => {
      authService.register.mockReturnValue(of(undefined));
      component.submit();
      expect(router.navigate).toHaveBeenCalledWith(['/login']);
      expect(component.onError).toBe(false);
    });

    it('should stay on the page and has error if register() fails', () => {
      authService.register.mockReturnValue(throwError(() => new Error('x')));
      component.submit();
      expect(component.onError).toBe(true);
      expect(router.navigate).not.toHaveBeenCalled();
    });
  });

  describe('template', () => {
    it('should disabled the submit button if form is invalid', () => {
      const btn = fixture.nativeElement.querySelector('button[type=submit]');
      expect(btn.disabled).toBe(true);
      component.form.setValue(valid);
      fixture.detectChanges();
      expect(btn.disabled).toBe(false);
    });

    it('should display error message when invalid form', () => {
      expect(fixture.nativeElement.querySelector('.error')).toBeNull();
      component.onError = true;
      fixture.detectChanges();
      expect(fixture.nativeElement.querySelector('.error')).not.toBeNull();
    });
  });
});

describe('RegisterComponent integration', () => {
  let fixture: ComponentFixture<RegisterComponent>;
  let component: RegisterComponent;
  let http: HttpTestingController;
  let router: Router;

  const fillAndSubmitForm = (isFailing: boolean = false) => {
    const payload = {
      email: 'test@test.fr',
      firstName: 'John',
      lastName: 'Doe',
      password: isFailing ? 'pass' : 'password',
    };

    component.form.setValue(payload);

    component.submit();

    return payload;
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    http.verify();
  });

  it('sends the form data and navigates to /login after success', async () => {
    const expectedBody = fillAndSubmitForm();
    const navigateSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);

    const req = http.expectOne({
      method: 'POST',
      url: '/api/auth/register',
    });

    expect(req.request.body).toEqual(expectedBody);

    req.flush(null);

    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });

  it('stays on /register and sets onError when the request fails', async () => {
    fillAndSubmitForm(true);
    const navigateSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);

    const req = http.expectOne({
      method: 'POST',
      url: '/api/auth/register',
    });

    req.flush(
      {
        code: 'INVALID_ARGUMENTS',
        message: 'Password should be between 6 and 40 characters',
      },
      { status: 400, statusText: 'Internal Server Error' },
    );

    expect(navigateSpy).not.toHaveBeenCalled();
    expect(component.onError).toBe(true);
  });
});
