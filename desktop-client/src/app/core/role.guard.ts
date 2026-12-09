import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Only ADMIN. This only hides the page: the real check is done by the backend (403). */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.role() === 'ADMIN' ? true : inject(Router).createUrlTree(['/vulnerabilities']);
};
