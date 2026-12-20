import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const loggatoGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.loggato() ? true : inject(Router).createUrlTree(['/login']);
};

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (!auth.loggato()) { return inject(Router).createUrlTree(['/login']); }
  return auth.admin() ? true : inject(Router).createUrlTree(['/catalogo']);
};
