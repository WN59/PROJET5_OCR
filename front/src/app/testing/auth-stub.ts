import { signal } from '@angular/core';
import { of } from 'rxjs';
import { UserProfile } from '../auth/auth';

/** Profil de test réutilisé par les specs. */
export const ALICE: UserProfile = {
  id: 1,
  email: 'alice@mdd.local',
  username: 'alice',
  subscriptions: [{ id: 1, name: 'Java', description: 'JVM' }],
};

/**
 * Double de test d'`AuthService` : état connecté par défaut, méthodes espionnées.
 * Utilisé par les composants qui affichent l'en-tête ou lisent le profil.
 */
export function authStub(loggedIn = true) {
  return {
    isLoggedIn: signal(loggedIn),
    user: signal<UserProfile | null>(loggedIn ? ALICE : null),
    token: signal<string | null>(loggedIn ? 'jwt' : null),
    me: jest.fn(() => of(ALICE)),
    login: jest.fn(),
    register: jest.fn(),
    updateProfile: jest.fn(),
    logout: jest.fn(),
    clearSession: jest.fn(),
  };
}

/** Saisit une valeur dans un champ de formulaire comme le ferait l'utilisateur. */
export function typeInto(root: HTMLElement, selector: string, value: string): void {
  const field = root.querySelector<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>(selector);
  if (!field) {
    throw new Error(`Champ introuvable : ${selector}`);
  }
  field.value = value;
  field.dispatchEvent(new Event(field instanceof HTMLSelectElement ? 'change' : 'input'));
}

/** Soumet le premier formulaire trouvé sous `root`. */
export function submitForm(root: HTMLElement, selector = 'form'): void {
  root.querySelector<HTMLFormElement>(selector)!.dispatchEvent(new Event('submit'));
}
