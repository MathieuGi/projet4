import { ComponentFixture, TestBed } from '@angular/core/testing';
import { expect, it, jest } from '@jest/globals';
import { SessionService } from 'src/app/core/service/session.service';

import { of } from 'rxjs';
import { LoginRequest } from 'src/app/core/models/loginRequest.interface';
import { AuthService } from 'src/app/core/service/auth.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  const authService = { login: jest.fn() };

  const valid: LoginRequest = { email: 'test@test.fr', password: 'password' };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [
        SessionService,
        { provide: AuthService, useValue: authService },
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
    beforeEach(() => {
      component.form.setValue(valid);
    });

    it('should call authService.login() with form value when submit', () => {
      authService.login.mockReturnValue(of(undefined));
      component.submit();

      expect(authService.login).toHaveBeenCalledWith(valid);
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
