import { Routes } from '@angular/router';
import { authGuard } from './auth/auth-guard';

/**
 * Routes de l’application. Chaque écran est chargé à la demande (`loadComponent`) ;
 * `authGuard` protège les pages réservées aux utilisateurs connectés.
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./home/home').then((m) => m.Home),
  },
  {
    path: 'login',
    loadComponent: () => import('./auth/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    loadComponent: () => import('./auth/register/register').then((m) => m.Register),
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () => import('./profile/profile').then((m) => m.Profile),
  },
  {
    path: 'topics',
    loadComponent: () => import('./topics/topics').then((m) => m.Topics),
  },
  {
    path: 'feed',
    canActivate: [authGuard],
    loadComponent: () => import('./feed/feed').then((m) => m.Feed),
  },
  {
    path: 'posts',
    canActivate: [authGuard],
    loadComponent: () => import('./posts/posts-list').then((m) => m.PostsList),
  },
  {
    path: 'posts/new',
    canActivate: [authGuard],
    loadComponent: () => import('./posts/post-create').then((m) => m.PostCreate),
  },
  {
    path: 'posts/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./posts/post-detail').then((m) => m.PostDetail),
  },
];
