import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { TEST_SESSION_INFORMATION } from 'src/app/test-data/test-session-information';
import { SessionInformation } from '../models/sessionInformation.interface';
import { SessionService } from './session.service';

describe('SessionService', () => {
  let service: SessionService;

  const user: SessionInformation = TEST_SESSION_INFORMATION;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SessionService);
  });

  it('should be logged out initially', () => {
    const emitted: boolean[] = [];
    service.$isLogged().subscribe((v) => emitted.push(v));

    expect(service.isLogged).toBe(false);
    expect(service.sessionInformation).toBeUndefined();
    expect(emitted).toEqual([false]);
  });

  it('should store the user and emit true on logIn', () => {
    const emitted: boolean[] = [];
    service.$isLogged().subscribe((v) => emitted.push(v));

    service.logIn(user);

    expect(service.isLogged).toBe(true);
    expect(service.sessionInformation).toEqual(user);
    expect(emitted).toEqual([false, true]);
  });

  it('should clear the user and emit false on logOut', () => {
    service.logIn(user);
    const emitted: boolean[] = [];
    service.$isLogged().subscribe((v) => emitted.push(v));

    service.logOut();

    expect(service.isLogged).toBe(false);
    expect(service.sessionInformation).toBeUndefined();
    expect(emitted).toEqual([true, false]);
  });
});
