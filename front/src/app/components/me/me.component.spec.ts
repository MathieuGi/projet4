import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Injectable } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { expect, it, jest } from '@jest/globals';
import { Observable, of } from 'rxjs';
import { SessionService } from 'src/app/core/service/session.service';
import { UserService } from 'src/app/core/service/user.service';
import { USER } from 'src/app/test-data/test-user';
import { MeComponent } from './me.component';

@Injectable()
class MockedUserService {
  getById = jest.fn();

  delete = jest.fn((id: string): Observable<any> => {
    return of(undefined);
  });
}

describe('MeComponent', () => {
  let component: MeComponent;
  let fixture: ComponentFixture<MeComponent>;
  let userService: UserService;

  const router = { back: jest.fn(), navigate: jest.fn() };

  const mockSessionService = {
    sessionInformation: {
      admin: USER.admin,
      id: USER.id,
    },
    logOut: jest.fn(),
  };

  const mockSnackBar = {
    open: jest.fn(),
  };

  const setup = (isAdmin?: boolean) => {
    userService = TestBed.inject(UserService);

    const user = { ...USER };
    if (isAdmin !== undefined) {
      user.admin = isAdmin;
    }

    jest.spyOn(userService, 'getById').mockReturnValue(of(user));

    fixture = TestBed.createComponent(MeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MeComponent],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        { provide: Router, useValue: router },
        { provide: UserService, useClass: MockedUserService },
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();
  });

  it('should retrieve current user infos', () => {
    setup();
    const id: string = mockSessionService.sessionInformation.id.toString();

    expect(userService.getById).toHaveBeenCalledTimes(1);
    expect(userService.getById).toHaveBeenCalledWith(id);
    expect(component.user).toEqual(USER);
  });

  it('should go back when clicking arrow button', () => {
    setup();
    const backBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
      '[data-testid="back-btn"]',
    );
    const backSpy = jest
      .spyOn(window.history, 'back')
      .mockImplementation(() => {});

    backBtn.click();

    expect(backSpy).toHaveBeenCalled();
  });

  describe('admin', () => {
    beforeEach(() => {
      setup(true);
    });

    it('should have text "You are admin"', () => {
      const adminText: HTMLParagraphElement =
        fixture.nativeElement.querySelector(
          '[data-testid="admin-text"]',
        ).textContent;

      expect(adminText).toBe('You are admin');
    });

    it('should not have delete button', () => {
      const deleteBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
        '[data-testid="delete-btn"]',
      );

      expect(deleteBtn).toBeFalsy();
    });
  });

  describe('not admin', () => {
    beforeEach(() => {
      setup();
    });
    it('should not display "you are admin"', () => {
      const adminText = fixture.nativeElement.querySelector(
        '[data-testid="admin-text"]',
      );

      expect(adminText).toBeFalsy();
    });

    it('should display a delete button', () => {
      const deleteButton: HTMLButtonElement =
        fixture.nativeElement.querySelector('[data-testid="delete-btn"]');

      expect(deleteButton).toBeTruthy();
    });

    it('should delete the account and redirect to "/" when clicking delete button', () => {
      const deleteSpy = jest
        .spyOn(userService, 'delete')
        .mockReturnValue(of(undefined));

      const deleteBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
        '[data-testid="delete-btn"]',
      );
      deleteBtn.click();

      expect(deleteSpy).toHaveBeenCalledTimes(1);
      expect(deleteSpy).toHaveBeenCalledWith(USER.id.toString());
      expect(mockSessionService.logOut).toHaveBeenCalledTimes(1);
      expect(router.navigate).toHaveBeenCalledWith(['/']);
    });
  });
});
