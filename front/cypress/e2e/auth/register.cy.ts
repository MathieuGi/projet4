import { faker } from '@faker-js/faker';

const user = {
  firstName: faker.person.firstName(),
  lastName: faker.person.lastName(),
  email: faker.internet.email(),
  password: faker.internet.password({ length: 8 }),
};

describe('Register e2e', () => {
  beforeEach(() => {
    cy.visit('/register');
  });

  it('should disable "Submit" button until all inputs are correctly field', () => {
    cy.get("button[type='submit']").first().as('submit');

    cy.get('@submit').should('be.disabled');

    cy.get('input[formControlName="firstName"]').type(user.firstName);
    cy.get('@submit').should('be.disabled');

    cy.get('input[formControlName="lastName"]').type(user.lastName);
    cy.get('@submit').should('be.disabled');

    cy.get('input[formControlName="email"]').type(user.email);
    cy.get('@submit').should('be.disabled');

    cy.get('input[formControlName="password"]').type(user.password);
    cy.get('@submit').should('not.be.disabled');
  });

  it('should diplay an error message if the backend send and error response', () => {
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 400,
      body: {},
    }).as('register');

    cy.get('input[formControlName="firstName"]').type(user.firstName);
    cy.get('input[formControlName="lastName"]').type(user.lastName);
    cy.get('input[formControlName="email"]').type(user.email);
    cy.get('input[formControlName="password"]').type(user.password);

    cy.get("button[type='submit']").click();

    cy.wait('@register').its('response.statusCode').should('eq', 400);

    cy.get('.error').should('be.visible').and('contain', 'An error occurred');
  });

  it('should register successfully and redirect to login', () => {
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 200,
      body: {},
    }).as('register');

    cy.get('input[formControlName="firstName"]').type(user.firstName);
    cy.get('input[formControlName="lastName"]').type(user.lastName);
    cy.get('input[formControlName="email"]').type(user.email);
    cy.get('input[formControlName="password"]').type(user.password);

    cy.get("button[type='submit']").click();

    cy.wait('@register').its('request.body').should('deep.equal', user);

    cy.url().should('include', '/login');
  });
});
