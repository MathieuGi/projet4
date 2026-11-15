import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';

import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TEST_SESSIONS } from 'src/app/test-data/test-sessions';
import { SessionApiService } from './session-api.service';

describe('SessionsService', () => {
  let service: SessionApiService;
  let httpMock: HttpTestingController;
  const session = TEST_SESSIONS[0];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SessionApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('all should GET api/session', () => {
    let result;
    service.all().subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/session');
    expect(req.request.method).toBe('GET');
    req.flush(TEST_SESSIONS);

    expect(result).toEqual(TEST_SESSIONS);
  });

  it('detail should GET api/session/:id', () => {
    let result;
    service.detail('1').subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/session/1');
    expect(req.request.method).toBe('GET');
    req.flush(session);

    expect(result).toEqual(session);
  });

  it('create should POST the session', () => {
    let result;
    service.create(session).subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/session');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(session);
    req.flush(session);
    expect(result).toEqual(session);
  });

  it('update should PUT the session on api/session/:id', () => {
    let result;
    service.update('1', session).subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/session/1');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(session);
    req.flush(session);
    expect(result).toEqual(session);
  });

  it('delete should DELETE api/session/:id', () => {
    let completed: boolean = false;
    service.delete('1').subscribe({ complete: () => (completed = true) });

    const req = httpMock.expectOne('api/session/1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);

    expect(completed).toBe(true);
  });

  it('participate should POST api/session/:id/participate/me with a null body', () => {
    service.participate('1').subscribe();

    const req = httpMock.expectOne('api/session/1/participate/me');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toBeNull();
    req.flush(null);
  });

  it('unParticipate should DELETE api/session/:id/participate/me', () => {
    service.unParticipate('1').subscribe();

    const req = httpMock.expectOne('api/session/1/participate/me');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
