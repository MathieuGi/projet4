import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { expect, jest } from '@jest/globals';

import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';
import { AppComponent } from './app.component';
import { SessionService } from './core/service/session.service';

describe('AppComponent', () => {
  const mockSessionService = {
    $isLogged: jest.fn(() => of(false)),
    logOut: jest.fn(),
  };

  beforeEach(async () => {
    jest.clearAllMocks();

    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();
  });

  const setup = (isLogged: boolean) => {
    mockSessionService.$isLogged.mockReturnValue(of(isLogged));

    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    return fixture;
  };

  it('should display the app title', () => {
    const fixture = setup(false);
    const title: HTMLSpanElement = fixture.nativeElement.querySelector(
      "[data-testid='title']",
    );

    expect(title.textContent).toBe('Yoga app');
  });

  it('should display Login and Register when logged out', () => {
    const fixture = setup(false);
    const navigation: HTMLDivElement = fixture.nativeElement.querySelector(
      '[data-testid="navigation"]',
    );

    expect(navigation.textContent).toContain('Login');
    expect(navigation.textContent).toContain('Register');
  });

  it('should display Sessions, Account and Logout when logged in', () => {
    const fixture = setup(true);
    const navigation: HTMLDivElement = fixture.nativeElement.querySelector(
      '[data-testid="navigation"]',
    );

    expect(navigation.textContent).toContain('Account');
    expect(navigation.textContent).toContain('Sessions');
    expect(navigation.textContent).toContain('Logout');
    expect(navigation.textContent).not.toContain('Login');
  });

  it('should log out and navigate to the root', () => {
    const router = TestBed.inject(Router);
    const navigateSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(AppComponent);
    fixture.componentInstance.logout();

    expect(mockSessionService.logOut).toHaveBeenCalledTimes(1);
    expect(navigateSpy).toHaveBeenCalledWith(['']);
  });
});
