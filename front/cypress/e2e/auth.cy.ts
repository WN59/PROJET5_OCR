describe('Compte utilisateur', () => {
  it('inscription depuis l’accueil puis arrivée sur le fil', () => {
    const suffix = Date.now();
    cy.visit('/');
    cy.contains('a', 'S’inscrire').click();

    cy.get('#register-username').type(`nouveau${suffix}`);
    cy.get('#register-email').type(`nouveau${suffix}@mdd.local`);
    cy.get('#register-password').type('Password1!');
    cy.get('form').submit();

    cy.location('pathname').should('eq', '/feed');
  });

  it('refuse un mot de passe trop faible à l’inscription', () => {
    cy.visit('/register');
    cy.get('#register-username').type('faible');
    cy.get('#register-email').type('faible@mdd.local');
    cy.get('#register-password').type('password');
    cy.get('form').submit();

    cy.get('#register-password-hint').should('be.visible');
    cy.location('pathname').should('eq', '/register');
  });

  it('connexion par nom d’utilisateur, persistance après rechargement, puis déconnexion', () => {
    cy.createUser().then((user) => {
      cy.visit('/login');
      cy.get('#login-id').type(user.username);
      cy.get('#login-password').type(user.password);
      cy.get('form').submit();
      cy.location('pathname').should('eq', '/feed');

      // Exigence ORION : la connexion persiste entre les sessions.
      cy.reload();
      cy.location('pathname').should('eq', '/feed');
      cy.contains('button', 'Se déconnecter').should('be.visible');

      cy.contains('button', 'Se déconnecter').click();
      cy.location('pathname').should('eq', '/');
      cy.visit('/feed');
      cy.location('pathname').should('eq', '/login');
    });
  });

  it('connexion par e-mail et message d’erreur sur mauvais mot de passe', () => {
    cy.createUser().then((user) => {
      cy.visit('/login');
      cy.get('#login-id').type(user.email);
      cy.get('#login-password').type('Mauvais1!');
      cy.get('form').submit();
      cy.contains('[role="alert"]', 'Identifiants invalides.');

      cy.get('#login-password').clear().type(user.password);
      cy.get('form').submit();
      cy.location('pathname').should('eq', '/feed');
    });
  });
});
