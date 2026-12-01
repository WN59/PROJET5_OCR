/**
 * Génère les captures d'écran de l'interface pour les annexes du justificatif.
 * Hors suite e2e : npm run captures (application démarrée, compte de démo alice).
 * Les images sont écrites dans cypress/screenshots/ui.cy.ts/.
 */
const SCREENS: { name: string; path: string; auth: boolean }[] = [
  { name: '01-accueil', path: '/', auth: false },
  { name: '02-connexion', path: '/login', auth: false },
  { name: '03-inscription', path: '/register', auth: false },
  { name: '04-fil', path: '/feed', auth: true },
  { name: '05-themes', path: '/topics', auth: true },
  { name: '06-article', path: '/posts/1', auth: true },
  { name: '07-creation-article', path: '/posts/new', auth: true },
  { name: '08-profil', path: '/profile', auth: true },
];

const VIEWPORTS = [
  { label: 'desktop', width: 1280, height: 800 },
  { label: 'mobile', width: 375, height: 812 },
] as const;

describe("Captures de l'interface", () => {
  for (const viewport of VIEWPORTS) {
    for (const screen of SCREENS) {
      it(`${screen.name} (${viewport.label})`, () => {
        cy.viewport(viewport.width, viewport.height);
        if (screen.auth) {
          cy.loginByApi('alice', 'Password1!');
        }
        cy.intercept('GET', '/api/posts/*/comments').as('comments');
        cy.visit(screen.path);
        if (screen.path.startsWith('/posts/1')) {
          cy.wait('@comments');
        }
        cy.get('main, .home').should('be.visible');
        cy.contains('Chargement').should('not.exist');
        cy.screenshot(`${screen.name}-${viewport.label}`, { capture: 'viewport', overwrite: true });
      });
    }
  }

  it('09-menu-mobile (mobile)', () => {
    cy.viewport(375, 812);
    cy.loginByApi('alice', 'Password1!');
    cy.visit('/feed');
    cy.get('.mdd-header__menu-btn').click();
    cy.get('#mdd-mobile-menu').should('be.visible');
    cy.screenshot('09-menu-mobile-mobile', { capture: 'viewport', overwrite: true });
  });
});
