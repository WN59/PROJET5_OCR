import { Topic } from '../topics/topic';

/** Profil renvoyé par l'API (jamais de mot de passe). */
export interface UserProfile {
  id: number;
  email: string;
  username: string;
  subscriptions: Topic[];
}

/** Réponse d'inscription, de connexion ou de modification du profil. */
export interface AuthResponse {
  token: string;
  type: string;
  user: UserProfile;
}

/** Données d'inscription. */
export interface RegisterPayload {
  email: string;
  username: string;
  password: string;
}

/** Données de connexion : `login` accepte l'e-mail ou le nom d'utilisateur. */
export interface LoginPayload {
  login: string;
  password: string;
}

/** Données de modification du profil. */
export interface UpdateProfilePayload {
  email: string;
  username: string;
  /** Vide = ne pas changer le mot de passe. */
  password?: string;
}
