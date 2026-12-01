/// <reference types="cypress" />

// Joint les captures des scénarios en échec au rapport HTML.
import 'cypress-mochawesome-reporter/register';

const TOKEN_KEY = 'mdd_jwt';

export interface TestUser {
  username: string;
  email: string;
  password: string;
}

declare global {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace Cypress {
    interface Chainable {
      /** Crée un compte unique par l'API (n'altère pas les comptes de démonstration). */
      createUser(): Chainable<TestUser>;
      /** Se connecte par l'API et dépose le JWT comme le ferait l'application. */
      loginByApi(login: string, password: string): Chainable<void>;
    }
  }
}

Cypress.Commands.add('createUser', () => {
  const suffix = `${Date.now()}${Cypress._.random(100, 999)}`;
  const user: TestUser = {
    username: `e2e${suffix}`,
    email: `e2e${suffix}@mdd.local`,
    password: 'Password1!',
  };
  return cy.request('POST', '/api/auth/register', user).then(() => user);
});

Cypress.Commands.add('loginByApi', (login: string, password: string) => {
  cy.request('POST', '/api/auth/login', { login, password }).then(({ body }) => {
    window.localStorage.setItem(TOKEN_KEY, body.token);
  });
});

export {};
