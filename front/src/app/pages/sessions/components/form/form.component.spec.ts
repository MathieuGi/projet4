import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { expect, jest } from '@jest/globals';
import { SessionApiService } from '../../../../core/service/session-api.service';

import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { DebugElement, Injectable } from '@angular/core';
import { By } from '@angular/platform-browser';
import {
  ActivatedRoute,
  convertToParamMap,
  provideRouter,
  Router,
} from '@angular/router';
import { Observable, of } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { SessionService } from '../../../../core/service/session.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { TEST_SESSIONS } from '../../../../test-data/test-sessions';
import { TEST_TEACHERS } from '../../../../test-data/test-teachers';
import { FormComponent } from './form.component';

@Injectable()
class MockedSessionApiService extends SessionApiService {
  override detail = (id: string): Observable<Session> => {
    const session: Session =
      TEST_SESSIONS.find((sess) => sess.id === Number(id)) || TEST_SESSIONS[0];
    return of(session);
  };
}

describe('FormComponent', () => {
  let component: FormComponent;
  let fixture: ComponentFixture<FormComponent>;
  let debugElement: DebugElement;
  let router: Router;
  let sessionApiService: SessionApiService;

  const mockSessionService = {
    sessionInformation: {
      admin: true,
    },
  };

  const mockTeacherService = {
    all: () => {
      return of(TEST_TEACHERS);
    },
  };

  const mockSnackBar = {
    open: jest.fn(),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FormComponent, NoopAnimationsModule],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: SessionService, useValue: mockSessionService },
        { provide: SessionApiService, useClass: MockedSessionApiService },
        { provide: TeacherService, useValue: mockTeacherService },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '1' }) } },
        },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();

    router = TestBed.inject(Router);
    sessionApiService = TestBed.inject(SessionApiService);
  });

  const createComponent = async () => {
    fixture = TestBed.createComponent(FormComponent);
    component = fixture.componentInstance;
    debugElement = fixture.debugElement;
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  };

  const fillField = (selector: string, value: string) => {
    const el: HTMLInputElement = fixture.nativeElement.querySelector(selector);
    el.value = value;
    el.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  };

  const submitForm = () => {
    const form = debugElement.query(By.css('form'));
    form.triggerEventHandler('ngSubmit', null);
    fixture.detectChanges();
  };

  const testSession = {
    name: 'yoga',
    date: '2026-12-12',
    teacher_id: TEST_TEACHERS[0].id,
    description: 'Une description',
  };

  describe('Not admin user', () => {
    it('should be redirected to /sessions', async () => {
      const navigateSpy = jest
        .spyOn(router, 'navigate')
        .mockResolvedValue(true);
      const sessionService = TestBed.inject(SessionService);
      sessionService.sessionInformation!.admin = false;
      await createComponent();
      fixture.detectChanges();

      expect(navigateSpy).toHaveBeenCalledWith(['/sessions']);
    });
  });

  describe('Create session', () => {
    beforeEach(async () => {
      jest.spyOn(router, 'url', 'get').mockReturnValue('/sessions/create');
      await createComponent();
    });

    it('should create', () => {
      expect(component).toBeTruthy();
      expect(component.onUpdate).toBe(false);
    });

    it('should have empty fields', () => {
      const nameField = fixture.nativeElement.querySelector(
        'input[formControlName="name"]',
      );
      const descriptionField = fixture.nativeElement.querySelector(
        'textarea[formControlName="description"]',
      );

      expect(nameField.value).toEqual('');
      expect(descriptionField.value).toEqual('');
    });

    it('should call sessionApiService.create() on submit in create mode', () => {
      const createSpy = jest
        .spyOn(sessionApiService, 'create')
        .mockReturnValue(of(TEST_SESSIONS[0]));

      component.sessionForm!.setValue(testSession);
      submitForm();

      expect(createSpy).toHaveBeenCalledTimes(1);
      expect(createSpy).toHaveBeenCalledWith(
        component.sessionForm!.getRawValue(),
      );
    });
  });

  describe('Edit session', () => {
    beforeEach(async () => {
      jest.spyOn(router, 'url', 'get').mockReturnValue('/sessions/update/1');
      await createComponent();
    });

    it('should display the values in fields', async () => {
      const expected =
        TEST_SESSIONS.find((s) => s.id === 1) ?? TEST_SESSIONS[0];

      const nameField: HTMLInputElement = fixture.nativeElement.querySelector(
        'input[formControlName="name"]',
      );

      const descriptionInput: HTMLTextAreaElement =
        fixture.nativeElement.querySelector(
          'textarea[formControlName="description"]',
        );

      expect(nameField.value).toEqual(expected.name);
      expect(descriptionInput.value).toEqual(expected.description);
    });

    it('should call sessionApiService.update() on submit in edit mode', () => {
      const sessionApiSpy = jest
        .spyOn(sessionApiService, 'update')
        .mockReturnValue(of(TEST_SESSIONS[0]));

      component.sessionForm!.setValue(testSession);
      submitForm();

      expect(sessionApiSpy).toHaveBeenCalledTimes(1);
      expect(sessionApiSpy).toHaveBeenCalledWith(
        '1',
        component.sessionForm!.getRawValue(),
      );
    });
  });

  describe('Form', () => {
    beforeEach(() => {
      createComponent();
    });

    it('should update when fields are filled in the template', () => {
      const expectedValues = {
        name: 'Yoga',
        date: '2026-12-12',
        teacher_id: 1,
        description: 'Une description',
      };
      fillField('input[formControlName="name"]', expectedValues.name);
      fillField('input[formControlName="date"]', expectedValues.date);
      fillField(
        'textarea[formControlName="description"]',
        expectedValues.description,
      );

      // Open the select
      const selectTrigger: HTMLElement = fixture.nativeElement.querySelector(
        '.mat-mdc-select-trigger',
      );
      selectTrigger.click();
      fixture.detectChanges();

      // Select an option
      const options = document.querySelectorAll<HTMLElement>('mat-option');
      expect(options.length).toBe(TEST_TEACHERS.length);
      options[0].click();
      fixture.detectChanges();

      expect(component.sessionForm!.getRawValue()).toEqual(expectedValues);
      expect(component.sessionForm!.valid).toBe(true);

      const saveButton: HTMLButtonElement = fixture.nativeElement.querySelector(
        'button[type="submit"]',
      );
      expect(saveButton.disabled).toBe(false);
    });

    it('should navigate to sessions after submit', () => {
      jest
        .spyOn(sessionApiService, 'create')
        .mockReturnValue(of(TEST_SESSIONS[0]));
      const navigateSpy = jest
        .spyOn(router, 'navigate')
        .mockResolvedValue(true);

      component.sessionForm!.setValue({
        name: 'Yoga',
        date: '2024-01-15',
        teacher_id: 1,
        description: 'Une description',
      });
      submitForm();

      expect(navigateSpy).toHaveBeenCalledWith(['sessions']);
    });

    it('should disable submit button if name field is empty', () => {
      const submitButton = debugElement.query(By.css('button[type="submit"]'));
      component.sessionForm!.setValue(testSession);

      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(false);

      component.sessionForm!.get('name')?.setValue('');
      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(true);
    });

    it('should disable submit button if date field is empty', () => {
      const submitButton = debugElement.query(By.css('button[type="submit"]'));
      component.sessionForm!.setValue(testSession);

      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(false);

      component.sessionForm!.get('date')?.setValue('');
      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(true);
    });

    it('should disable submit button if teacher_id field is empty', () => {
      const submitButton = debugElement.query(By.css('button[type="submit"]'));
      component.sessionForm!.setValue(testSession);

      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(false);

      component.sessionForm!.get('teacher_id')?.setValue('');
      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(true);
    });

    it('should disable submit button if description field is empty', () => {
      const submitButton = debugElement.query(By.css('button[type="submit"]'));
      component.sessionForm!.setValue(testSession);

      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(false);

      component.sessionForm!.get('description')?.setValue('');
      fixture.detectChanges();
      expect(submitButton.nativeElement.disabled).toBe(true);
    });
  });
});

describe('integration ', () => {
  let component: FormComponent;
  let fixture: ComponentFixture<FormComponent>;

  beforeEach(async () => {
    const mockSessionService = {
      sessionInformation: {
        admin: true,
      },
    };

    await TestBed.configureTestingModule({
      imports: [FormComponent],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: SessionService, useValue: mockSessionService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(FormComponent);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  it('should send POST request', () => {
    const router = TestBed.inject(Router);
    const http = TestBed.inject(HttpTestingController);
    const navigateSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);
    const form = component.sessionForm;

    const teacherReq = http.expectOne({ method: 'GET', url: 'api/teacher' });

    teacherReq.flush([{ id: 1, lastName: 'Lastname', firstName: 'Firstname' }]);

    form!.setValue({
      name: 'Session name',
      date: new Date('2026-12-12'),
      teacher_id: 1,
      description: 'Lorem ipsum',
    });

    component.submit();

    const sessionReq = http.expectOne({ method: 'POST', url: 'api/session' });

    expect(sessionReq.request.body).toEqual({
      name: 'Session name',
      date: new Date('2026-12-12'),
      teacher_id: 1,
      description: 'Lorem ipsum',
    });

    sessionReq.flush(null);

    expect(navigateSpy).toHaveBeenCalledWith(['sessions']);
    http.verify();
  });
});
