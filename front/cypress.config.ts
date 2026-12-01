import { defineConfig } from 'cypress';
import mochawesomeReporter from 'cypress-mochawesome-reporter/plugin';

/**
 * Tests de bout en bout : l'application doit tourner (MySQL Docker, API :8080, front :4200).
 * Voir README, section « Tests ».
 * Chaque exécution produit un rapport HTML autonome dans `cypress/reports/html/index.html`
 * (graphiques, détail des scénarios, captures des échecs intégrées).
 */
export default defineConfig({
  reporter: 'cypress-mochawesome-reporter',
  reporterOptions: {
    reportDir: 'cypress/reports/html',
    reportTitle: 'MDD : tests de bout en bout (Cypress)',
    reportPageTitle: 'MDD : rapport des tests e2e',
    charts: true,
    embeddedScreenshots: true,
    inlineAssets: true,
    saveAllAttempts: false,
  },
  e2e: {
    baseUrl: 'http://localhost:4200',
    specPattern: 'cypress/e2e/**/*.cy.ts',
    supportFile: 'cypress/support/e2e.ts',
    video: false,
    viewportWidth: 1280,
    viewportHeight: 800,
    setupNodeEvents(on) {
      mochawesomeReporter(on);
      // Fenêtre Chrome plus grande que les viewports testés : pas de mise à l'échelle ni de barres
      // de défilement parasites sur les captures.
      on('before:browser:launch', (browser, launchOptions) => {
        if (browser.family === 'chromium' && browser.name !== 'electron') {
          launchOptions.args.push('--window-size=1400,1000');
        }
        return launchOptions;
      });
    },
  },
});
