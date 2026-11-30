describe('Account', () => {
  it('should display "You are admin" on my account when connected as admin', () => {
    cy.visit('/login');
    cy.loginAs('admin');

    cy.url().should('include', '/sessions');

    cy.get('[routerLink="me"]').click();

    cy.url().should('include', '/me');

    cy.get('[data-testid="admin-text"]').should('contain', 'You are admin');
  });

  it('should display a delete button instead of "You are admin" on my account when connected as normal user', () => {
    cy.visit('/login');
    cy.loginAs('user');

    cy.url().should('include', '/sessions');

    cy.get('[routerLink="me"]').click();

    cy.url().should('include', '/me');

    cy.get('[data-testid="admin-text"]').should('not.exist');
    cy.get('[data-testid="delete-btn"]').should('be.visible');
  });

  it('should delete user and redirect to /login if delete button is clicked', () => {
    cy.intercept('DELETE', '/api/user/*', {
      statusCode: 200,
    }).as('delete');

    cy.visit('/login');
    cy.loginAs('user');
    cy.get('[routerLink="me"]').click();

    cy.get('[data-testid="delete-btn"]').click();

    cy.wait('@delete').then(({ request, response }) => {
      expect(request.url).to.include('/api/user/4');
      expect(response?.statusCode).to.eq(200);
    });
  });
});
