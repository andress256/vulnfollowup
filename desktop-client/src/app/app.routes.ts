import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { adminGuard } from './core/role.guard';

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
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./dashboard/dashboard').then(m => m.Dashboard),
  },
  {
    path: 'import',
    canActivate: [authGuard, adminGuard],
    loadComponent: () => import('./import/import').then(m => m.ImportPage),
  },
  // TODO: vulnerabilities/:id detail page, create/edit forms
  { path: '', pathMatch: 'full', redirectTo: 'vulnerabilities' },
  { path: '**', redirectTo: 'vulnerabilities' },
];