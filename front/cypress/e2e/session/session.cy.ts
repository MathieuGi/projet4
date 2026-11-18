const sessionsFixture = [
  {
    id: 1,
    name: 'Session name',
    description: 'Session description',
    date: '2026-12-12T00:00:00.000Z',
    teacher_id: 1,
    users: [],
    createdAt: '2026-11-02T13:49:16.000Z',
    updatedAt: '2026-11-02T13:49:16.000Z',
  },
];

const teacherFixture = {
  id: 1,
  firstName: 'Jean',
  lastName: 'Dupont',
  createdAt: '2026-11-02T13:49:16.000Z',
  updatedAt: '2026-11-02T13:49:16.000Z',
};

describe('session as admin', () => {
  it('should be able to create a session', () => {
    cy.intercept('GET', '/api/teacher', {
      statusCode: 200,
      body: [teacherFixture],
    });
    cy.intercept('POST', '/api/session', {
      statusCode: 200,
    }).as('createSession');

    cy.loginAs('admin');
    cy.url().should('contain', '/sessions');

    cy.get('[data-testid="create-btn"]').click();
    cy.url().should('contain', '/sessions/create');

    cy.get('input[formControlName="name"]').type('Session name');
    cy.get('input[formControlName="date"]').type('2026-12-12');
    cy.get('[formControlName="teacher_id"]').click();
    cy.get('mat-option').first().click();
    cy.get('textarea[formControlName="description"]').type(
      'Session description',
    );

    cy.get('button[type="submit"]').click();

    cy.wait('@createSession').then(({ request, response }) => {
      expect(request.body).to.have.property('name', 'Session name');
      expect(request.body).to.have.property('date', '2026-12-12');
      expect(request.body).to.have.property('teacher_id', 1);
      expect(request.body).to.have.property(
        'description',
        'Session description',
      );
      expect(response?.statusCode).to.eq(200);
    });

    cy.url().should('contain', '/sessions');
  });

  it('should be able to edit a session', () => {
    cy.intercept('GET', '/api/session', {
      statusCode: 200,
      body: sessionsFixture,
    });
    cy.intercept('GET', '/api/session/1', {
      statusCode: 200,
      body: sessionsFixture[0],
    });
    cy.intercept('GET', '/api/teacher', {
      statusCode: 200,
      body: [teacherFixture],
    });
    cy.intercept('PUT', '/api/session/1', {
      statusCode: 200,
      body: sessionsFixture[0],
    }).as('updateSession');

    cy.loginAs('admin');

    cy.get('[data-testid="edit-btn"]').click();
    cy.url().should('contain', '/sessions/update/1');

    cy.get('input[formControlName="name"]').clear().type('Updated session');
    cy.get('textarea[formControlName="description"]')
      .clear()
      .type('Updated description');

    cy.get('button[type="submit"]').click();

    cy.wait('@updateSession').then(({ request, response }) => {
      expect(request.body).to.have.property('name', 'Updated session');
      expect(request.body).to.have.property(
        'description',
        'Updated description',
      );
      expect(request.body).to.have.property('teacher_id', 1);
      expect(response?.statusCode).to.eq(200);
    });

    cy.url().should('contain', '/sessions');
  });
});
describe('session as user', () => {
  beforeEach(() => {
    cy.intercept('GET', '/api/session', {
      statusCode: 200,
      body: sessionsFixture,
    });
  });

  it('should be able to see the session list', () => {
    cy.loginAs('user');

    cy.url().should('contain', '/sessions');
  });

  it('should be able to view a session details', () => {
    cy.intercept('GET', '/api/session/1', {
      statusCode: 200,
      body: sessionsFixture[0],
    });
    cy.intercept('GET', '/api/teacher/1', {
      statusCode: 200,
      body: teacherFixture,
    });

    cy.loginAs('user');

    cy.get('[data-testid="detail-btn"]').click();
    cy.url().should('contain', '/sessions/detail/1');

    cy.get('[data-testid="session-name"]').should(
      'contain.text',
      'Session Name',
    );
    cy.get('[data-testid="teacher-name"]').should(
      'contain.text',
      'Jean DUPONT',
    );
    cy.get('[data-testid="attendees-count"]').should(
      'contain.text',
      '0 attendees',
    );
    cy.get('mat-card-content').should('contain.text', 'Session description');

    cy.get('[data-testid="delete-btn"]').should('not.exist');
    cy.get('[data-testid="participation-btns"]').should('exist');
  });

  it('should be able to participate and then unparticipate', () => {
    let attendees: number[] = [];
    let userId = 0;

    cy.intercept('POST', '/api/auth/login').as('login');

    cy.intercept('GET', '/api/session/1', (req) => {
      req.reply({
        statusCode: 200,
        body: { ...sessionsFixture[0], users: attendees },
      });
    });
    cy.intercept('GET', '/api/teacher/1', {
      statusCode: 200,
      body: teacherFixture,
    });
    cy.intercept('POST', '/api/session/1/participate/me', (req) => {
      attendees = [userId];
      req.reply({ statusCode: 200, body: { message: 'Participated' } });
    }).as('participate');
    cy.intercept('DELETE', '/api/session/1/participate/me', (req) => {
      attendees = [];
      req.reply({ statusCode: 200, body: { message: 'Unparticipated' } });
    }).as('unparticipate');

    cy.loginAs('user');

    cy.wait('@login').then(({ response }) => {
      const id = response?.body.id;
      expect(id).to.be.a('number');
      if (typeof id !== 'number') {
        throw new Error('The login response did not contain a numeric user id');
      }
      userId = id;
    });

    cy.get('[data-testid="detail-btn"]').click();
    cy.get('[data-testid="attendees-count"]').should(
      'contain.text',
      '0 attendees',
    );

    cy.get('[data-testid="participation-btns"] button').click();
    cy.wait('@participate');
    cy.get('[data-testid="attendees-count"]').should(
      'contain.text',
      '1 attendees',
    );

    cy.get('[data-testid="participation-btns"] button').click();
    cy.wait('@unparticipate');
    cy.get('[data-testid="attendees-count"]').should(
      'contain.text',
      '0 attendees',
    );
  });
});
