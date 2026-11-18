import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./login/login').then(m => m.Login),
  },
  {
    path: 'vulnerabilities',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./vulnerabilities/vulnerability-list').then(m => m.VulnerabilityList),
  },
  // TODO: vulnerabilities/:id detail page
  // TODO: dashboard (charts), create/edit forms
  { path: '', pathMatch: 'full', redirectTo: 'vulnerabilities' },
  { path: '**', redirectTo: 'vulnerabilities' },
];