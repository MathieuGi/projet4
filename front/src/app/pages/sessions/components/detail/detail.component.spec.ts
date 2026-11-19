import { ComponentFixture, TestBed } from '@angular/core/testing';
import { expect, it, jest } from '@jest/globals';
import { SessionService } from '../../../../core/service/session.service';

import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import {
  ActivatedRoute,
  convertToParamMap,
  provideRouter,
  Router,
} from '@angular/router';
import { of } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { Teacher } from '../../../../core/models/teacher.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { TEST_SESSIONS } from '../../../../test-data/test-sessions';
import { TEST_TEACHERS } from '../../../../test-data/test-teachers';
import { DetailComponent } from './detail.component';

describe('DetailComponent', () => {
  let component: DetailComponent;
  let fixture: ComponentFixture<DetailComponent>;

  const session: Session = TEST_SESSIONS[0];
  const teacher: Teacher = TEST_TEACHERS[0];
  const USER_ID = 5;
  const mockSessionService = {
    sessionInformation: { admin: false, id: USER_ID },
  };
  const mockSessionApiService = {
    detail: jest.fn(),
    delete: jest.fn(),
    participate: jest.fn(),
    unParticipate: jest.fn(),
  };
  const mockTeacherService = { detail: jest.fn() };
  const router = { navigate: jest.fn() };
  const route = {
    snapshot: { paramMap: convertToParamMap({ id: session.id!.toString() }) },
  };

  const mockSnackBar = {
    open: jest.fn(),
  };

  const setup = (admin: boolean, users: number[] = []) => {
    mockSessionService.sessionInformation = { admin, id: USER_ID };
    session.users = users;
    mockSessionApiService.detail.mockReturnValue(of(session));
    mockTeacherService.detail.mockReturnValue(of(teacher));

    fixture = TestBed.createComponent(DetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  beforeEach(async () => {
    jest.resetAllMocks();

    await TestBed.configureTestingModule({
      imports: [DetailComponent],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        { provide: SessionApiService, useValue: mockSessionApiService },
        { provide: TeacherService, useValue: mockTeacherService },
        { provide: Router, useValue: router },
        { provide: ActivatedRoute, useValue: route },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();
  });

  describe('init', () => {
    it('should fetch session with route id and its teacher', () => {
      setup(false);
      expect(mockSessionApiService.detail).toHaveBeenCalledWith(
        session.id!.toString(),
      );
      expect(mockTeacherService.detail).toHaveBeenCalledWith(
        teacher.id!.toString(),
      );
    });

    it('should display teacher name', () => {
      setup(false);

      const expected = teacher.firstName + ' ' + teacher.lastName.toUpperCase();
      const teacherName = fixture.nativeElement.querySelector(
        '[data-testid="teacher-name"]',
      ) as HTMLSpanElement;

      expect(teacherName.textContent).toBe(expected);
    });

    it('should display session name', () => {
      setup(false);

      const expected = session.name;
      const sessionName = fixture.nativeElement.querySelector(
        '[data-testid="session-name"]',
      ) as HTMLHeadElement;

      expect(sessionName.textContent).toBe(expected);
    });

    it('should display attendees count', () => {
      setup(false, [1, 2]);
      const attendeesNumber = fixture.nativeElement.querySelector(
        '[data-testid="attendees-count"]',
      ) as HTMLSpanElement;

      expect(attendeesNumber.textContent).toBe('2 attendees');
    });
  });

  describe('as admin', () => {
    beforeEach(() => setup(true));

    it('should only display the Delete button', () => {
      const deleteBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
        '[data-testid="delete-btn"]',
      );
      expect(deleteBtn.textContent).toContain('Delete');
    });

    it('should delete session and navigate to sessions', () => {
      const deleteBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
        '[data-testid="delete-btn"]',
      );

      mockSessionApiService.delete.mockReturnValue(of(undefined));
      deleteBtn.click();

      expect(mockSessionApiService.delete).toHaveBeenCalledWith('1');
      expect(router.navigate).toHaveBeenCalledWith(['sessions']);
    });
  });

  describe('as user', () => {
    it('should display a button "Participate" when not participating to the session', () => {
      setup(false, [1, 2]);
      const participationBtn: HTMLDivElement =
        fixture.nativeElement.querySelector(
          '[data-testid="participation-btns"]',
        );

      expect(component.isParticipate).toBe(false);
      expect(participationBtn.textContent).toContain('Participate');
      expect(participationBtn.textContent).not.toContain('Do not participate');
    });

    it('should display a button "Do not participate" when participating to the session', () => {
      setup(false, [1, 2, 5]);
      const participationBtn: HTMLDivElement =
        fixture.nativeElement.querySelector(
          '[data-testid="participation-btns"]',
        );

      expect(component.isParticipate).toBe(true);
      expect(participationBtn.textContent).toContain('Do not participate');
    });

    it('should call participate with ids and refetch the session', () => {
      setup(false, []);
      const participationBtn: HTMLButtonElement =
        fixture.nativeElement.querySelector(
          '[data-testid="participation-btns"] button',
        );
      mockSessionApiService.participate.mockReturnValue(of(undefined));

      participationBtn.click();

      expect(mockSessionApiService.participate).toHaveBeenCalledWith(
        session.id!.toString(),
      );
      expect(mockSessionApiService.detail).toHaveBeenCalledTimes(2);
    });

    it('should increment attendees and switch button after participating', () => {
      setup(false, []);
      const attendees: HTMLSpanElement = fixture.nativeElement.querySelector(
        "[data-testid='attendees-count']",
      );
      let participationBtn: HTMLButtonElement =
        fixture.nativeElement.querySelector(
          '[data-testid="participation-btns"] button',
        );
      expect(attendees.textContent).toContain('0 attendees');

      mockSessionApiService.participate.mockReturnValue(of(undefined));
      session.users = [USER_ID];
      mockSessionApiService.detail.mockReturnValue(of(session));
      participationBtn.click();
      fixture.detectChanges();

      participationBtn = fixture.nativeElement.querySelector(
        '[data-testid="participation-btns"] button',
      );

      expect(attendees.textContent).toContain('1 attendees');
      expect(participationBtn.textContent).toContain('Do not participate');
    });

    it('should decrement attendees and switch button after unparticipating', () => {
      setup(false, [USER_ID]);
      const attendees: HTMLSpanElement = fixture.nativeElement.querySelector(
        "[data-testid='attendees-count']",
      );
      let participationBtn: HTMLButtonElement =
        fixture.nativeElement.querySelector(
          '[data-testid="participation-btns"] button',
        );
      expect(attendees.textContent).toContain('1 attendees');

      mockSessionApiService.unParticipate.mockReturnValue(of(undefined));
      session.users = [];
      mockSessionApiService.detail.mockReturnValue(of(session));
      participationBtn.click();
      fixture.detectChanges();

      participationBtn = fixture.nativeElement.querySelector(
        '[data-testid="participation-btns"] button',
      );

      expect(attendees.textContent).toContain('0 attendees');
      expect(participationBtn.textContent).toContain('Participate');
    });
  });

  describe('navigation', () => {
    it('should go back in history when clicking the back arrow', () => {
      setup(false);
      const backSpy = jest
        .spyOn(window.history, 'back')
        .mockImplementation(() => {});
      const backBtn: HTMLButtonElement = fixture.nativeElement.querySelector(
        '[data-testid="back-btn"]',
      );

      backBtn.click();

      expect(backSpy).toHaveBeenCalled();
      backSpy.mockRestore();
    });
  });
});

describe('DetailComponent integration', () => {
  let fixture: ComponentFixture<DetailComponent>;
  let component: DetailComponent;
  let http: HttpTestingController;

  const sessionId = '42';
  const userId = 7;

  const mockTeacherService = {
    detail: jest.fn().mockReturnValue(of(TEST_TEACHERS[0])),
  };

  const makeSession = (users: number[]): Session => ({
    id: Number(sessionId),
    name: 'Session test',
    description: 'Description de test',
    date: new Date('2026-11-19'),
    teacher_id: 1,
    users,
  });

  const createComponent = (users: number[]) => {
    TestBed.inject(SessionService).logIn({
      token: 'test-token',
      type: 'Bearer',
      id: userId,
      username: 'test@example.com',
      firstName: 'Test',
      lastName: 'User',
      admin: false,
    });

    fixture = TestBed.createComponent(DetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const initialRequest = http.expectOne({
      method: 'GET',
      url: `api/session/${sessionId}`,
    });
    initialRequest.flush(makeSession(users));
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap({ id: sessionId }),
            },
          },
        },
        { provide: TeacherService, useValue: mockTeacherService },
        { provide: MatSnackBar, useValue: { open: jest.fn() } },
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('sends the participation POST and refreshes the session', () => {
    createComponent([]);

    component.participate();

    const participationRequest = http.expectOne({
      method: 'POST',
      url: `api/session/${sessionId}/participate/me`,
    });
    expect(participationRequest.request.body).toBeNull();
    participationRequest.flush(null);

    const refreshRequest = http.expectOne({
      method: 'GET',
      url: `api/session/${sessionId}`,
    });
    refreshRequest.flush(makeSession([userId]));

    fixture.detectChanges();

    expect(component.session?.users).toEqual([userId]);
    expect(component.isParticipate).toBe(true);
  });

  it('sends the unparticipation DELETE and refreshes the session', () => {
    createComponent([userId]);

    component.unParticipate();

    const unparticipationRequest = http.expectOne({
      method: 'DELETE',
      url: `api/session/${sessionId}/participate/me`,
    });
    unparticipationRequest.flush(null);

    const refreshRequest = http.expectOne({
      method: 'GET',
      url: `api/session/${sessionId}`,
    });
    refreshRequest.flush(makeSession([]));

    fixture.detectChanges();

    expect(component.session?.users).toEqual([]);
    expect(component.isParticipate).toBe(false);
  });
});
