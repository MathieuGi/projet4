import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';

import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { USER } from 'src/app/test-data/test-user';
import { UserService } from './user.service';

describe('UserService', () => {
  let service: UserService;
  let httpMock: HttpTestingController;
  const user = USER;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('getById should GET api/user/:id', () => {
    let result;
    service.getById('2').subscribe((res) => (result = res));

    const req = httpMock.expectOne('api/user/2');
    expect(req.request.method).toBe('GET');

    req.flush(user);

    expect(result).toEqual(user);
  });

  it('delete should DELETE api/user/:id', () => {
    let completed = false;
    service.delete('2').subscribe({ complete: () => (completed = true) });

    const req = httpMock.expectOne('api/user/2');
    expect(req.request.method).toBe('DELETE');

    req.flush(null);
    expect(completed).toBe(true);
  });
});
