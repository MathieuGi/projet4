describe('Login', () => {
  it('Login successfull', () => {
    cy.visit('/login');

    cy.intercept('POST', '/api/auth/login', {
      body: {
        id: 1,
        username: 'userName',
        firstName: 'firstName',
        lastName: 'lastName',
        admin: true,
      },
    });

    cy.intercept(
      {
        method: 'GET',
        url: '/api/session',
      },
      [],
    ).as('session');

    cy.get('input[formControlName=email]').type('yoga@studio.com');
    cy.get('input[formControlName=password]').type(
      `${'test!1234'}{enter}{enter}`,
    );

    cy.url().should('include', '/sessions');
  });

  it('Get a token after login', () => {
    cy.intercept('POST', '/api/auth/login').as('login');
    cy.intercept('GET', '/api/session', []).as('sessions');

    cy.visit('/login');

    cy.get('input[formControlName=email]').type('yoga@studio.com');
    cy.get('input[formControlName=password]').type(`${'test!1234'}`);
    cy.get('button[type="submit"]').click();

    cy.wait('@login').then(({ request, response }) => {
      expect(request.body).to.deep.equal({
        email: 'yoga@studio.com',
        password: 'test!1234',
      });

      expect(response, 'réponse de login').to.exist;
      expect(response!.statusCode).to.eq(200);
      expect(response!.body.token).to.be.a('string').and.not.be.empty;
    });

    cy.url().should('include', '/sessions');
  });

  it('should failed to access /sessions while not logged in', () => {
    cy.visit('/sessions');
    cy.url().should('include', '/login');
  });

  it('should access sessions pages after login as admin', () => {
    cy.loginAs('admin');

    cy.url().should('include', '/sessions');
  });
});

describe('Logout', () => {
  it('should redirect to /login after clicking Logout button', () => {
    cy.loginAs('user');

    cy.get('[data-testid="navigation"]').contains('Logout').click();

    cy.url().should('include', '/login');
    cy.get('[data-testid="navigation"]').should('contain.text', 'Login');
    cy.get('[data-testid="navigation"]').should('not.contain.text', 'Logout');

    cy.visit('/sessions');
    cy.url().should('include', '/login');
  });
});
