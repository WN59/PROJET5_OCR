describe('Thèmes, fil, articles et commentaires', () => {
  beforeEach(() => {
    cy.createUser().then((user) => cy.loginByApi(user.username, user.password));
  });

  it('abonnement depuis les thèmes, article dans le fil, désabonnement depuis le profil', () => {
    cy.visit('/feed');
    cy.contains('Abonne-toi').should('exist');

    // Thèmes : le bouton devient inactif « Déjà abonné »
    cy.visit('/topics');
    cy.contains('li', 'DevOps').within(() => {
      cy.contains('button', "S'abonner").click();
      cy.contains('button', 'Déjà abonné').should('be.disabled');
    });

    // Création d'un article sur ce thème : auteur et date fixés par le serveur
    const title = `Article e2e ${Date.now()}`;
    cy.visit('/feed');
    cy.contains('a', 'Créer un article').click();
    cy.get('#post-topic').select('DevOps');
    cy.get('#post-title').type(title);
    cy.get('#post-content').type('Contenu écrit par Cypress.');
    cy.get('form').submit();

    cy.location('pathname').should('match', /^\/posts\/\d+$/);
    cy.contains('h1', title);
    cy.contains('DevOps');

    // Commentaire
    cy.get('#comment-content').type('Premier commentaire');
    cy.get('.detail__form').submit();
    cy.contains('.detail__comment', 'Premier commentaire');

    // L'article apparaît dans le fil
    cy.get('a.app-back').click();
    cy.contains('.mdd-card__title', title);

    // Désabonnement uniquement depuis le profil
    cy.visit('/profile');
    cy.contains('li', 'DevOps').within(() => cy.contains('button', 'Se désabonner').click());
    cy.contains('li', 'DevOps').should('not.exist');
  });

  it('tri du fil du plus ancien au plus récent', () => {
    cy.request('/api/topics').then(({ body }) => {
      const java = body.find((t: { name: string }) => t.name === 'Java');
      const token = window.localStorage.getItem('mdd_jwt');
      cy.request({
        method: 'POST',
        url: `/api/topics/${java.id}/subscribe`,
        headers: { Authorization: `Bearer ${token}` },
      });
    });

    cy.intercept('GET', '/api/posts/feed?sort=asc').as('feedAsc');
    cy.visit('/feed');
    cy.get('.mdd-card__title').first().invoke('text').as('newest', { type: 'static' });
    cy.contains('button', 'Trier par').click();
    cy.wait('@feedAsc');
    cy.get('@newest').then((newest) => {
      cy.get('.mdd-card__title').first().should('not.have.text', newest);
    });
  });
});
