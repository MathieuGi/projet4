import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { DebugElement, Injectable } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { expect } from '@jest/globals';
import { BehaviorSubject, Observable } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { SessionService } from '../../../../core/service/session.service';
import { TEST_SESSIONS } from '../../../../test-data/test-sessions';
import { ListComponent } from './list.component';

@Injectable()
class MockedSessionApiService extends SessionApiService {
  subject = new BehaviorSubject<Session[]>([]);

  emit = (sessions: Session[]) => {
    this.subject.next(sessions);
  };

  override all = (): Observable<Session[]> => {
    return this.subject.asObservable();
  };
}

describe('ListComponent', () => {
  let component: ListComponent;
  let fixture: ComponentFixture<ListComponent>;
  let debugElement: DebugElement;

  const mockSessionService = {
    sessionInformation: {
      admin: false,
    },
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MatCardModule, MatIconModule],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        { provide: SessionApiService, useClass: MockedSessionApiService },
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ListComponent);
    component = fixture.componentInstance;
    debugElement = fixture.debugElement;

    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Admin user', () => {
    beforeEach(() => {
      mockSessionService.sessionInformation.admin = true;
      fixture.detectChanges();
    });

    it('should display a create button', () => {
      const createBtn = debugElement.query(
        By.css('[data-testid="create-btn"]'),
      );
      expect(createBtn).toBeTruthy();
    });

    it('should display edit buttons', () => {
      const sessionApiService = TestBed.inject(
        SessionApiService,
      ) as MockedSessionApiService;

      sessionApiService.emit(TEST_SESSIONS);
      fixture.detectChanges();

      const editButtons = debugElement.queryAll(
        By.css("[data-testid='edit-btn']"),
      );
      expect(editButtons.length).toBe(TEST_SESSIONS.length);
    });
  });

  describe('Not admin user', () => {
    beforeEach(() => {
      mockSessionService.sessionInformation.admin = false;
      fixture.detectChanges();
    });

    it('should hide create button', () => {
      const createBtn = debugElement.query(
        By.css('[data-testid="create-btn"]'),
      );
      expect(createBtn).toBeFalsy();
    });

    it('should hide edit buttons', () => {
      const editButtons = debugElement.queryAll(
        By.css("[data-testid='edit-btn']"),
      );
      expect(editButtons.length).toBe(0);
    });

    it('should display the list of sessions', () => {
      const sessionApiService = TestBed.inject(
        SessionApiService,
      ) as MockedSessionApiService;

      sessionApiService.emit(TEST_SESSIONS);
      fixture.detectChanges();

      const sessions = debugElement.queryAll(
        By.css("[data-testid='session-card']"),
      );
      expect(sessions.length).toBe(TEST_SESSIONS.length);
    });
  });
});
