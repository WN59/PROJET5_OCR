import { Topic } from '../topics/topic';

export interface UserProfile {
  id: number;
  email: string;
  username: string;
  subscriptions: Topic[];
}

export interface AuthResponse {
  token: string;
  type: string;
  user: UserProfile;
}

export interface RegisterPayload {
  email: string;
  username: string;
  password: string;
}

export interface LoginPayload {
  login: string;
  password: string;
}

export interface UpdateProfilePayload {
  email: string;
  username: string;
  /** Vide = ne pas changer le mot de passe. */
  password?: string;
}
