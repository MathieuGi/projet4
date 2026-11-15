import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';

import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TEST_TEACHERS } from 'src/app/test-data/test-teachers';
import { TeacherService } from './teacher.service';

describe('TeacherService', () => {
  let service: TeacherService;
  let httpMock: HttpTestingController;
  const teacher = TEST_TEACHERS[0];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TeacherService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('all should GET api/teacher', () => {
    let result;
    service.all().subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/teacher');
    expect(req.request.method).toBe('GET');
    req.flush(teacher);

    expect(result).toEqual(teacher);
  });

  it('detail should get api/teacher/:id', () => {
    let result;
    service.detail('3').subscribe((r) => (result = r));

    const req = httpMock.expectOne('api/teacher/3');
    expect(req.request.method).toBe('GET');
    req.flush(teacher);

    expect(result).toEqual(teacher);
  });
});
