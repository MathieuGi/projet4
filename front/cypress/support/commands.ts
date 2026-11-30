// ***********************************************
// This example namespace declaration will help
// with Intellisense and code completion in your
// IDE or Text Editor.
// ***********************************************
type UserRole = 'admin' | 'user';

declare namespace Cypress {
  interface Chainable<Subject = any> {
    loginAs(role: UserRole): Chainable<string>;
  }
}

const credentials: Record<UserRole, { email: string; password: string }> = {
  admin: { email: 'yoga@studio.com', password: 'test!1234' },
  user: { email: 't1@test.fr', password: 'password' },
};

Cypress.Commands.add('loginAs', (role: UserRole) => {
  const { email, password } = credentials[role];

  cy.visit('/login');
  cy.get('input[formControlName=email]').type(email);
  cy.get('input[formControlName=password]').type(password, { log: false });
  cy.get('button[type="submit"]').click();

  return cy.url().should('include', '/sessions');
});

//
// ***********************************************
// This example commands.js shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************
//
//
// -- This is a parent command --
// Cypress.Commands.add("login", (email, password) => { ... })
//
//
// -- This is a child command --
// Cypress.Commands.add("drag", { prevSubject: 'element'}, (subject, options) => { ... })
//
//
// -- This is a dual command --
// Cypress.Commands.add("dismiss", { prevSubject: 'optional'}, (subject, options) => { ... })
//
//
// -- This will overwrite an existing command --
// Cypress.Commands.overwrite("visit", (originalFn, url, options) => { ... })
