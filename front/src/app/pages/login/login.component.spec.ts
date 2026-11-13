import { ComponentFixture, TestBed } from '@angular/core/testing';
import { expect, it, jest } from '@jest/globals';
import { SessionService } from 'src/app/core/service/session.service';

import { By } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginRequest } from 'src/app/core/models/loginRequest.interface';
import { SessionInformation } from 'src/app/core/models/sessionInformation.interface';
import { AuthService } from 'src/app/core/service/auth.service';
import { LoginComponent } from './login.component';

const sessionInfo: SessionInformation = {
  id: 1,
  token: 'token',
  type: 'Barear',
  firstName: 'firstname',
  lastName: 'lastname',
  admin: false,
  username: 'email@test.fr',
};

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  const authService: Partial<AuthService> = {
    login: (loginRequest: LoginRequest) => {
      return of(sessionInfo);
    },
  };
  const router = { navigate: jest.fn() };

  const valid: LoginRequest = { email: 'test@test.fr', password: 'password' };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [
        SessionService,
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router },
      ],
      imports: [LoginComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Validation', () => {
    beforeEach(() => {
      component.form.setValue(valid);
    });

    it('should accept valid form', () => {
      expect(component.form.valid).toBe(true);
    });

    it.each(['email', 'password'] as const)(
      'should has error if %s is empty',
      (field) => {
        const f = component.form.controls[field];
        f.setValue('');
        expect(f.valid).toBe(false);
      },
    );

    it.each(['test', 'test@', '@test.fr', 'space d@test.fr'])(
      'should has error if email format is invalid',
      (email) => {
        const emailField = component.form.controls.email;
        emailField.setValue(email);

        expect(emailField.hasError('email')).toBe(true);
      },
    );
  });

  describe('submit', () => {
    it('should call authService.login() with form value when submit', () => {
      const loginSpy = jest.spyOn(authService, 'login');

      component.form.setValue(valid);
      component.submit();

      expect(loginSpy).toHaveBeenCalledWith(valid);
    });

    it('should redirect to /sessions if login succeeds', () => {
      component.form.setValue(valid);
      component.submit();

      expect(router.navigate).toHaveBeenCalledWith(['/sessions']);
    });

    it('should display an error if login fails', () => {
      jest
        .spyOn(authService, 'login')
        .mockReturnValue(throwError(() => new Error()));

      component.form.setValue(valid);
      component.submit();
      fixture.detectChanges();

      const error = fixture.debugElement.query(
        By.css('[data-testid="login-error"]'),
      );

      expect(component.onError).toBe(true);
      expect(error).toBeTruthy();
      expect(error.nativeElement.textContent).toContain('An error occurred');
    });
  });

  describe('Template', () => {
    it('should disable the submit button if form is invalid', () => {
      const form = component.form;
      const submitBtn = fixture.nativeElement.querySelector(
        'button[type=submit]',
      ) as HTMLButtonElement;

      form.setValue(valid);
      fixture.detectChanges();
      expect(submitBtn.disabled).toBe(false);

      form.controls.email.setValue('invalidEmail');
      fixture.detectChanges();
      expect(submitBtn.disabled).toBe(true);
    });

    it('should display an error message if login failed', () => {});
  });
});
